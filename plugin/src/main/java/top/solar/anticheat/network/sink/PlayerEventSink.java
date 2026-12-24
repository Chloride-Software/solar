package top.solar.anticheat.network.sink;

import top.solar.anticheat.network.packet.AcPacketEvent;

import java.util.UUID;

@FunctionalInterface
public interface PlayerEventSink {
    void accept(UUID playerId, AcPacketEvent event);
}
