package top.solar.anticheat.module;

import io.netty.channel.Channel;
import com.github.retrooper.packetevents.PacketEvents;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.network.InboundGuard;
import top.solar.anticheat.network.OutboundGuard;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.player.PlayerDataManager;
import top.solar.anticheat.server.listener.bukkit.ProtectionListener;
import top.solar.anticheat.server.logging.FileLogger;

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
        Bukkit.getPluginManager().registerEvents(new ProtectionListener(), this.plugin);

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
