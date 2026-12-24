package top.solar.anticheat.user.tracker.impl;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPing;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerWindowConfirmation;
import io.netty.channel.Channel;
import lombok.Getter;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.PacketDirection;
import top.solar.anticheat.network.packet.client.ClientKeepAliveEvent;
import top.solar.anticheat.network.packet.client.ClientTransactionEvent;
import top.solar.anticheat.network.packet.client.FlyingEvent;
import top.solar.anticheat.network.packet.server.ServerKeepAliveEvent;
import top.solar.anticheat.network.packet.server.ServerTransactionEvent;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.user.tracker.Tracker;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

@Getter
public final class ConnectionTracker extends Tracker {
    private final Map<Long, Long> keepAliveMap = new HashMap<>();
    private final Map<Integer, Long> transactionMap = new HashMap<>();

    private final Deque<Confirmation> confirmations = new ArrayDeque<>();
    private boolean kicked;

    private int transactionPing, keepAlivePing;
    private volatile int latency;
    private volatile double averageLatency = -1.0D;
    private double latencyVariance;
    private int transactionId = Short.MIN_VALUE;

    private long lastFlying, flyingDelay;
    private long lastKeepAlive = System.currentTimeMillis(),
            lastTransaction = System.currentTimeMillis();

    private int ticksSinceLag;
    private volatile long provenTime;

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

    public void confirm(final Runnable runnable) {
        final Channel channel = (Channel) PacketEvents.getAPI().getPlayerManager().getChannel(this.data.getPlayer());

        if (channel == null || channel.eventLoop().inEventLoop()) {
            this.sendConfirmation(runnable);
        } else {
            channel.eventLoop().execute(() -> this.sendConfirmation(runnable));
        }
    }

    private synchronized void sendConfirmation(final Runnable runnable) {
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
            this.provenTime = oldest.sentAt();
            this.sample((int) (System.currentTimeMillis() - oldest.sentAt()));
            oldest.action().run();
        } else if (this.confirmations.stream().anyMatch(confirmation -> confirmation.id() == id)) {
            this.kick("Transaction answered out of order");
        }
    }

    private void sample(final int sample) {
        this.latency = sample;

        if (this.averageLatency < 0.0D) {
            this.averageLatency = sample;
            return;
        }

        final double weight = sample - this.averageLatency > 150.0D ? 0.005D : 0.05D;

        final double difference = sample - this.averageLatency;
        this.averageLatency += difference * weight;
        this.latencyVariance = (1.0D - weight) * (this.latencyVariance + weight * difference * difference);
    }

    public synchronized double getLatencyDeviation() {
        return Math.sqrt(this.latencyVariance);
    }

    public synchronized long getCurrentLatency() {
        final Confirmation oldest = this.confirmations.peek();

        return Math.max(this.latency, oldest == null ? 0L : System.currentTimeMillis() - oldest.sentAt());
    }

    public synchronized long getExcessLatency() {
        return this.averageLatency < 0.0D ? 0L : (long) (this.getCurrentLatency() - this.averageLatency);
    }

    private synchronized void checkTimeout(final long now) {
        final Confirmation oldest = this.confirmations.peek();

        if (oldest != null && now - oldest.sentAt() > this.data.getOverrides().timedOutLimit() * 1000L) {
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
