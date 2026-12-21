package top.solar.anticheat.data.tracker;

import lombok.RequiredArgsConstructor;
import top.solar.anticheat.core.event.AcPacketEvent;
import top.solar.anticheat.data.PlayerData;

@RequiredArgsConstructor
public abstract class Tracker {
    protected final PlayerData data;

    public void handle(final AcPacketEvent event) {
    }

    public void handlePost(final AcPacketEvent event) {
    }
}
