package top.solar.anticheat.player.tracker.impl;

import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPing;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerWindowConfirmation;
import lombok.Getter;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.network.event.packet.client.ClientKeepAliveEvent;
import top.solar.anticheat.network.event.packet.client.ClientTransactionEvent;
import top.solar.anticheat.network.event.packet.client.FlyingEvent;
import top.solar.anticheat.network.event.packet.server.ServerKeepAliveEvent;
import top.solar.anticheat.network.event.packet.server.ServerTransactionEvent;
import top.solar.anticheat.network.event.PacketDirection;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.player.tracker.Tracker;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

@Getter
public final class ConnectionTracker extends Tracker {
    private final Map<Long, Long> keepAliveMap = new HashMap<>();
    private final Map<Integer, Long> transactionMap = new HashMap<>();

    private final Deque<Confirmation> confirmations = new ArrayDeque<>();
    private final long confirmationTimeout = 1000L * Math.min(120,
            SolarMain.get().getPlugin().getConfig().getInt("timed_out_limit", 25));
    private boolean kicked;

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
        if (event.kind().getDirection() == PacketDirection.CLIENT) {
            this.checkTimeout(event.getTimestamp());
        }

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

            this.receiveConfirmation(id);
        } else if (event instanceof FlyingEvent) {
            final long now = event.getTimestamp();

            this.flyingDelay = now - this.lastFlying;
            this.lastFlying = now;

            if (this.flyingDelay < 30 || this.flyingDelay > 70) {
                this.ticksSinceLag = 0;
            }
        }
    }

    public synchronized void confirm(final Runnable runnable) {
        this.transactionId = this.transactionId > 0 ? Short.MIN_VALUE : this.transactionId + 1;
        this.confirmations.add(new Confirmation(this.transactionId, System.currentTimeMillis(), runnable));

        if (this.data.getVersion().serverUsesPingPong()) {
            this.data.send(new WrapperPlayServerPing(this.transactionId));
        } else {
            this.data.send(new WrapperPlayServerWindowConfirmation(0, (short) this.transactionId, false));
        }
    }

    private synchronized void receiveConfirmation(final int id) {
        final Confirmation oldest = this.confirmations.peek();

        if (oldest != null && oldest.id() == id) {
            this.confirmations.poll();
            oldest.action().run();
        } else if (this.confirmations.stream().anyMatch(confirmation -> confirmation.id() == id)) {
            this.kick("Transaction answered out of order");
        }
    }

    private synchronized void checkTimeout(final long now) {
        final Confirmation oldest = this.confirmations.peek();

        if (oldest != null && now - oldest.sentAt() > this.confirmationTimeout) {
            this.kick("Timed out");
        }
    }

    private void kick(final String reason) {
        if (this.kicked) return;

        this.kicked = true;
        this.data.haram(reason);
    }

    private record Confirmation(int id, long sentAt, Runnable action) {
    }
}
