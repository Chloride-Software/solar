package top.solar.anticheat.alert;

import org.bukkit.configuration.file.FileConfiguration;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.alert.impl.ThreadedAlertHandler;
import top.solar.anticheat.check.Check;
import top.solar.anticheat.check.CheckSnapshot;
import top.solar.anticheat.check.CheckState;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.punishment.PunishmentHandler;
import top.solar.anticheat.punishment.impl.ProductionPunishmentHandler;
import top.solar.anticheat.punishment.impl.TestingPunishmentHandler;
import top.solar.anticheat.server.config.Settings;
import top.solar.anticheat.server.logging.FileLogger;
import top.solar.anticheat.server.message.Messages;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.user.settings.ViewerSettings;
import top.solar.api.check.CheckType;
import top.solar.api.event.Events;
import top.solar.api.user.event.DetectionAlertEvent;
import top.solar.api.user.event.MitigationEvent;
import top.solar.api.user.event.type.PunishmentType;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AlertManager {
    private static final String DEFAULT_REASON = "Cheating";

    private final AlertHandler alertHandler = new ThreadedAlertHandler();
    private final PunishmentHandler punishmentHandler = SolarMain.TEST_MODE || SolarMain.get(Settings.class).isDeveloperMode()
            ? new TestingPunishmentHandler()
            : new ProductionPunishmentHandler();
    private final Map<UUID, Map<CheckType, Long>> lastMitigations = new ConcurrentHashMap<>();

    public void handleAlert(final Part part, final int violations, final String debug) {
        final PlayerData data = part.getData();
        final String name = data.getPlayer().getName();

        SolarMain.get(FileLogger.class).log(String.format("%s failed %s (%s) x%d %s",
                name, part.getName(), part.getType(), violations, debug));

        final String message = Messages.ALERT
                .replace("{player}", name)
                .replace("{check}", part.getName())
                .replace("{type}", part.getType())
                .replace("{dev}", part.getState() != CheckState.STABLE ? "&6*" : "")
                .replace("{vl}", Integer.toString(violations));
        final DetectionAlertEvent event = new DetectionAlertEvent(data.getUser(), CheckSnapshot.of(part, violations),
                message, debug, this.clickCommand(name));
        SolarMain.get(Events.class).callEvent(event);
        if (event.cancelled()) return;

        final String hover = String.join("\n",
                "&eCheck: &6" + part.getType(),
                " ",
                "&6" + event.details(),
                " ",
                "&ePing: &6" + data.getConnectionTracker().getTransactionPing() + "ms"
                        + " &eMaxVl: &6" + part.getCheck().getMaxVl()
                        + " &eState: &6" + part.getState().getDisplayName());
        this.alertHandler.handle(SolarMain.get(ViewerSettings.class).getAlertViewers(),
                event.chatAlertMessage(), hover, event.actionCommand());
    }

    public boolean handleMitigation(final PlayerData data, final CheckSnapshot check, final String details) {
        final long now = System.currentTimeMillis();
        final Map<CheckType, Long> times = this.lastMitigations.computeIfAbsent(data.getUuid(), key -> new ConcurrentHashMap<>());
        final Long last = times.get(check.type());
        final boolean verbose = last != null && now - last < 1000L;
        final String name = data.getPlayer().getName();

        final MitigationEvent event = new MitigationEvent(data.getUser(), check, Messages.MITIGATION
                .replace("{player}", name)
                .replace("{type}", check.name()), details, this.clickCommand(name), verbose);
        SolarMain.get(Events.class).callEvent(event);
        if (event.cancelled()) return false;
        if (verbose) return true;

        times.put(check.type(), now);
        SolarMain.get(FileLogger.class).log(name + " mitigated " + check.name());
        this.alertHandler.handle(SolarMain.get(ViewerSettings.class).getMitigationViewers(),
                event.chatAlertMessage(), "&6" + event.details(), event.actionCommand());

        return true;
    }

    public boolean handlePunishment(final Check check, final Part part) {
        if (!check.isPunishing()) return false;

        final PunishmentType type = part.getPunishmentType();
        final List<String> commands = check.getPunishments().isEmpty() ? this.commands(type) : check.getPunishments();

        return this.punishmentHandler.punish(check.getData(), type, commands,
                Set.of(check.getCategory().getType()), DEFAULT_REASON);
    }

    public boolean handlePunishment(final PlayerData data, final PunishmentType type, final String reason) {
        return this.punishmentHandler.punish(data, type, this.commands(type), Set.of(), reason);
    }

    public void forget(final UUID uuid) {
        this.lastMitigations.remove(uuid);
    }

    private List<String> commands(final PunishmentType type) {
        return this.config().getStringList(type == PunishmentType.KICK ? "kick_commands" : "ban_commands");
    }

    private String clickCommand(final String name) {
        return this.config().getString("click_command", "/tp {player}").replace("{player}", name);
    }

    private FileConfiguration config() {
        return SolarMain.get().getPlugin().getConfig();
    }
}
