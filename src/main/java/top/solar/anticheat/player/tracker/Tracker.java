package top.solar.anticheat.player.tracker;

import lombok.RequiredArgsConstructor;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.player.PlayerData;

@RequiredArgsConstructor
public abstract class Tracker {
    protected final PlayerData data;

    public void handle(final AcPacketEvent event) {
    }

    public void handlePost(final AcPacketEvent event) {
    }
}
