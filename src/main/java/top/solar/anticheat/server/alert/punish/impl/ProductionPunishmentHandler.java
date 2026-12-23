package top.solar.anticheat.server.alert.punish.impl;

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

    @Override
    public void punish(final Check check) {
        if (!check.isPunishing()) return;

        final FileConfiguration config = SolarMain.get().getPlugin().getConfig();
        final Player player = check.getData().getPlayer();
        final long now = System.currentTimeMillis();
        final Long last = this.lastPunishments.get(player.getUniqueId());

        if (last != null && now - last < config.getLong("ban_cool_down", 5) * 1000L) return;

        this.lastPunishments.put(player.getUniqueId(), now);

        final List<String> commands = check.getPunishments().isEmpty()
                ? config.getStringList("ban_commands")
                : check.getPunishments();

        commands.forEach(command -> this.execute(command
                .replace("%player%", player.getName())
                .replace("{player}", player.getName())));
    }

    private void execute(final String command) {
        Bukkit.getScheduler().runTask(SolarMain.get().getPlugin(),
                () -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command));
    }
}
