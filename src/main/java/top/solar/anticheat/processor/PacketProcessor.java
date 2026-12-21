package top.solar.anticheat.processor;

import top.solar.anticheat.core.event.AcPacketEvent;
import top.solar.anticheat.data.PlayerData;
import top.solar.anticheat.data.tracker.Tracker;

public abstract class PacketProcessor {
    protected final PlayerData data;

    public PacketProcessor(final PlayerData data) {
        this.data = data;
    }

    public abstract void handle(final AcPacketEvent event);

    protected final void handleProcessors(final AcPacketEvent event, final boolean post) {
        for (final Tracker manager : this.data.getTrackers()) {
            if (post) {
                manager.handlePost(event);
            } else {
                manager.handle(event);
            }
        }
    }
}
