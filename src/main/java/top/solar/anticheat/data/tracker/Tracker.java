package top.solar.anticheat.data.tracker;

import ac.artemis.packet.spigot.wrappers.GPacket;
import lombok.RequiredArgsConstructor;
import top.solar.anticheat.data.PlayerData;

@RequiredArgsConstructor
public abstract class Tracker {
    protected final PlayerData data;

    public void handle(final GPacket packet) {
    }

    public void handlePost(final GPacket packet) {
    }
}
