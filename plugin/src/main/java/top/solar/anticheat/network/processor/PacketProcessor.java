package top.solar.anticheat.network.processor;

import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.server.profiler.Profiler;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.user.tracker.Tracker;

public abstract class PacketProcessor {
    protected final PlayerData data;

    public PacketProcessor(final PlayerData data) {
        this.data = data;
    }

    public abstract void handle(final AcPacketEvent event);

    protected final void handleProcessors(final AcPacketEvent event, final boolean post) {
        for (final Tracker manager : this.data.getTrackers()) {
            Profiler.time(manager.getClass().getSimpleName(), () -> {
                if (post) {
                    manager.handlePost(event);
                } else {
                    manager.handle(event);
                }
            });
        }
    }
}
