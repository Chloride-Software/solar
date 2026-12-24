package top.solar.anticheat.module.impl;

import com.github.retrooper.packetevents.PacketEvents;
import io.netty.channel.Channel;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.module.Module;
import top.solar.anticheat.network.listener.InboundGuard;
import top.solar.anticheat.network.listener.OutboundGuard;
import top.solar.anticheat.server.logging.FileLogger;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.user.PlayerDataManager;

@RequiredArgsConstructor
public final class MitigationModule implements Module {
    private final JavaPlugin plugin;
    private FileLogger fileLogger;

    @Override
    public void enable() {
        this.fileLogger = new FileLogger(this.plugin);
        SolarMain.install(FileLogger.class, this.fileLogger);
        this.fileLogger.start();

        PacketEvents.getAPI().getEventManager().registerListener(new InboundGuard());
        PacketEvents.getAPI().getEventManager().registerListener(new OutboundGuard());

        Bukkit.getScheduler().runTaskTimer(this.plugin, () -> {
            for (final PlayerData data : SolarMain.get(PlayerDataManager.class).getAll()) {
                final Object channel = PacketEvents.getAPI().getPlayerManager().getChannel(data.getPlayer());

                if (channel != null) data.getMitigationTracker().tick((Channel) channel);
            }
        }, 1L, 1L);
    }

    @Override
    public void disable() {
        if (this.fileLogger != null) this.fileLogger.flush();
    }
}
