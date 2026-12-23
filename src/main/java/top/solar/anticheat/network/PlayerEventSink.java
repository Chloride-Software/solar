package top.solar.anticheat.network;

import top.solar.anticheat.network.event.AcPacketEvent;

import java.util.UUID;

@FunctionalInterface
public interface PlayerEventSink {
    void accept(UUID playerId, AcPacketEvent event);
}
