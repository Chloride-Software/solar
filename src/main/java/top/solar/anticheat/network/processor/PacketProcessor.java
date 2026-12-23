package top.solar.anticheat.network.processor;

import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.player.tracker.Tracker;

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
