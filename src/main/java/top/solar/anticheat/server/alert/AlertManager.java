package top.solar.anticheat.server.alert;

import java.util.concurrent.ConcurrentHashMap;
import java.util.UUID;
import java.util.Map;

import org.bukkit.entity.Player;
import org.bukkit.Bukkit;
import top.solar.anticheat.util.string.ChatUtil;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.server.message.Messages;
import top.solar.anticheat.server.logging.FileLogger;
import top.solar.anticheat.server.config.Settings;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.server.alert.handler.AlertHandler;
import top.solar.anticheat.server.alert.handler.AlertHandlerFactory;
import top.solar.anticheat.server.alert.punish.PunishmentHandler;
import top.solar.anticheat.server.alert.punish.PunishmentHandlerFactory;
import top.solar.anticheat.check.Check;
import top.solar.anticheat.check.Part;


public class AlertManager {
    private final AlertHandler alertHandler = new AlertHandlerFactory().build();
    private final PunishmentHandler punishmentHandler = new PunishmentHandlerFactory()
            .setTesting(SolarMain.TEST_MODE || SolarMain.get(Settings.class).isDeveloperMode())
            .build();
    private final Map<String, Long> lastMitigations = new ConcurrentHashMap<>();

    public void handleAlert(final Part check, final int violations, final String debug) {
        SolarMain.get(FileLogger.class).log(String.format("%s failed %s (%s) x%d %s",
                check.getData().getPlayer().getName(), check.getName(), check.getType(), violations, debug));
        this.alertHandler.handle(SolarMain.get(ViewerSettings.class).getAlertViewers(), check, violations, debug);
    }

    public void handleMitigation(final PlayerData data, final String type) {
        final long now = System.currentTimeMillis();
        final String key = data.getUuid() + type;
        final Long last = this.lastMitigations.get(key);

        if (last != null && now - last < 1000L) return;

        this.lastMitigations.put(key, now);

        final String message = ChatUtil.translate(Messages.MITIGATION
                .replace("{player}", data.getPlayer().getName())
                .replace("{type}", type));

        SolarMain.get(FileLogger.class).log(data.getPlayer().getName() + " mitigated " + type);

        Bukkit.getScheduler().runTask(SolarMain.get().getPlugin(), () -> {
            for (final UUID viewer : SolarMain.get(ViewerSettings.class).getMitigationViewers()) {
                final Player player = Bukkit.getPlayer(viewer);

                if (player != null) player.sendMessage(message);
            }
        });
    }

    public void handlePunishment(final Check check, final Part part) {
        this.punishmentHandler.punish(check, part);
    }
}
