package top.solar.anticheat.punishment.impl;

import org.bukkit.Bukkit;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.punishment.PunishmentHandler;
import top.solar.anticheat.user.PlayerData;
import top.solar.api.check.CheckType;
import top.solar.api.event.Events;
import top.solar.api.user.event.PunishmentEvent;
import top.solar.api.user.event.type.PunishmentType;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ProductionPunishmentHandler implements PunishmentHandler {
    private final Map<UUID, Long> lastBans = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastKicks = new ConcurrentHashMap<>();

    @Override
    public boolean punish(final PlayerData data, final PunishmentType type, final List<String> commands,
                          final Set<CheckType> checkTypes, final String reason) {
        final boolean kick = type == PunishmentType.KICK;
        final Map<UUID, Long> previous = kick ? this.lastKicks : this.lastBans;
        final long coolDown = 1000L * SolarMain.get().getPlugin().getConfig()
                .getLong(kick ? "kick_cool_down" : "ban_cool_down", 5);
        final long now = System.currentTimeMillis();
        final Long last = previous.get(data.getUuid());
        if (last != null && now - last < coolDown) return false;

        previous.put(data.getUuid(), now);

        final PunishmentEvent event = new PunishmentEvent(data.getUser(), type, checkTypes, reason);
        SolarMain.get(Events.class).callEvent(event);
        if (event.cancelled()) return false;

        final String name = data.getPlayer().getName();
        commands.forEach(command -> this.execute(command
                .replace("%player%", name)
                .replace("{player}", name)
                .replace("{reason}", event.reason())));

        return true;
    }

    private void execute(final String command) {
        Bukkit.getScheduler().runTask(SolarMain.get().getPlugin(),
                () -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command));
    }
}
