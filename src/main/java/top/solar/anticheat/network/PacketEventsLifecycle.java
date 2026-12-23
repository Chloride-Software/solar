package top.solar.anticheat.network;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.PacketEventsAPI;
import io.github.retrooper.packetevents.factory.spigot.SpigotPacketEventsBuilder;
import org.bukkit.plugin.Plugin;

public final class PacketEventsLifecycle {
    private PacketEventsLifecycle() {
    }

    public static void load(final Plugin plugin) {
        PacketEvents.setAPI(SpigotPacketEventsBuilder.build(plugin));
        PacketEvents.getAPI().getSettings().reEncodeByDefault(false).checkForUpdates(false);
        PacketEvents.getAPI().load();
    }

    public static void init() {
        PacketEvents.getAPI().init();
    }

    public static void terminate() {
        final PacketEventsAPI<?> api = PacketEvents.getAPI();
        if (api != null && api.isInitialized()) {
            api.terminate();
        }
    }
}
