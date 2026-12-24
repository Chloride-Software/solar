package top.solar.anticheat.server.alert.punish.impl;

import top.solar.anticheat.check.api.enums.CheckState;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.server.alert.punish.PunishmentHandler;
import top.solar.anticheat.check.Check;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ProductionPunishmentHandler implements PunishmentHandler {
    private final Map<UUID, Long> lastPunishments = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastKicks = new ConcurrentHashMap<>();

    @Override
    public void punish(final Check check, final Part part) {
        if (!check.isPunishing()) return;

        final FileConfiguration config = SolarMain.get().getPlugin().getConfig();
        final Player player = check.getData().getPlayer();
        final long now = System.currentTimeMillis();
        final boolean kick = part.getState() != CheckState.STABLE;
        final Map<UUID, Long> previous = kick ? this.lastKicks : this.lastPunishments;
        final Long last = previous.get(player.getUniqueId());

        if (last != null && now - last < config.getLong(kick ? "kick_cool_down" : "ban_cool_down", 5) * 1000L) return;

        previous.put(player.getUniqueId(), now);

        final List<String> commands = !check.getPunishments().isEmpty()
                ? check.getPunishments()
                : config.getStringList(kick ? "kick_commands" : "ban_commands");

        commands.forEach(command -> this.execute(command
                .replace("%player%", player.getName())
                .replace("{player}", player.getName())));
    }

    private void execute(final String command) {
        Bukkit.getScheduler().runTask(SolarMain.get().getPlugin(),
                () -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command));
    }
}
