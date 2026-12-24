package top.solar.anticheat.user.tracker;

import lombok.RequiredArgsConstructor;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.user.PlayerData;

@RequiredArgsConstructor
public abstract class Tracker {
    protected final PlayerData data;

    public void handle(final AcPacketEvent event) {
    }

    public void handlePost(final AcPacketEvent event) {
    }
}
