package top.solar.anticheat.data.tracker.impl;

import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPing;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerWindowConfirmation;
import lombok.Getter;
import top.solar.anticheat.core.event.AcPacketEvent;
import top.solar.anticheat.core.event.packet.client.ClientKeepAliveEvent;
import top.solar.anticheat.core.event.packet.client.ClientTransactionEvent;
import top.solar.anticheat.core.event.packet.client.FlyingEvent;
import top.solar.anticheat.core.event.packet.server.ServerKeepAliveEvent;
import top.solar.anticheat.core.event.packet.server.ServerTransactionEvent;
import top.solar.anticheat.data.PlayerData;
import top.solar.anticheat.data.tracker.Tracker;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Getter
public final class ConnectionTracker extends Tracker {
    private final Map<Long, Long> keepAliveMap = new HashMap<>();
    private final Map<Integer, Long> transactionMap = new HashMap<>();

    private final Map<Integer, Runnable> confirmationMap = new HashMap<>();

    private int transactionPing, keepAlivePing;
    private int transactionId = Short.MIN_VALUE;

    private long lastFlying, flyingDelay;
    private long lastKeepAlive = System.currentTimeMillis(),
            lastTransaction = System.currentTimeMillis();

    private int ticksSinceLag;

    public ConnectionTracker(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof ServerKeepAliveEvent) {
            this.keepAliveMap.put(((ServerKeepAliveEvent) event).getId(), event.getTimestamp());
        } else if (event instanceof ServerTransactionEvent) {
            this.transactionMap.put(((ServerTransactionEvent) event).getId(), event.getTimestamp());
        } else if (event instanceof ClientKeepAliveEvent) {
            final long id = ((ClientKeepAliveEvent) event).getId();

            this.keepAliveMap.computeIfPresent(id, (key, time) -> {
                this.keepAlivePing = (int) (event.getTimestamp() - time);
                this.lastKeepAlive = event.getTimestamp();

                return time;
            });

            this.keepAliveMap.remove(id);
        } else if (event instanceof ClientTransactionEvent) {
            final int id = ((ClientTransactionEvent) event).getId();

            this.transactionMap.computeIfPresent(id, (key, time) -> {
                this.transactionPing = (int) (event.getTimestamp() - time);
                this.lastTransaction = event.getTimestamp();

                return time;
            });

            this.transactionMap.remove(id);

            Optional.ofNullable(this.confirmationMap.remove(id))
                    .ifPresent(Runnable::run);
        } else if (event instanceof FlyingEvent) {
            final long now = event.getTimestamp();

            this.flyingDelay = now - this.lastFlying;
            this.lastFlying = now;

            if (this.flyingDelay < 30 || this.flyingDelay > 70) {
                this.ticksSinceLag = 0;
            }
        }
    }

    public void confirm(final Runnable runnable) {
        this.transactionId = this.transactionId > 0 ? Short.MIN_VALUE : this.transactionId + 1;
        this.confirmationMap.put(this.transactionId, runnable);

        if (this.data.getVersion().serverUsesPingPong()) {
            this.data.send(new WrapperPlayServerPing(this.transactionId));
        } else {
            this.data.send(new WrapperPlayServerWindowConfirmation(0, (short) this.transactionId, false));
        }
    }
}
