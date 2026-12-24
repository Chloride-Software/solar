package top.solar.anticheat.network.sink.impl;

import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.EventKind;
import top.solar.anticheat.network.sink.PlayerEventSink;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.logging.Logger;

public final class LoggingSink implements PlayerEventSink {
    private final Logger logger;
    private final AtomicIntegerArray counts = new AtomicIntegerArray(EventKind.values().length);

    public LoggingSink(final Logger logger) {
        this.logger = logger;
    }

    @Override
    public void accept(final UUID playerId, final AcPacketEvent event) {
        final int count = this.counts.incrementAndGet(event.kind().ordinal());
        if (count <= 3 || count % 2000 == 0) {
            this.logger.info("[net] " + event.kind() + " #" + count + " " + playerId + " " + event);
        }
    }
}
