package top.solar.anticheat.net;

import top.solar.anticheat.core.event.AcPacketEvent;

import java.util.UUID;

@FunctionalInterface
public interface PlayerEventSink {
    void accept(UUID playerId, AcPacketEvent event);
}
