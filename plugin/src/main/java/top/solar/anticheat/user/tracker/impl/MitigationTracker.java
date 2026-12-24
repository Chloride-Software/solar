package top.solar.anticheat.user.tracker.impl;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.wrapper.PacketWrapper;
import io.netty.channel.Channel;
import lombok.Getter;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.server.config.Settings;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.user.tracker.Tracker;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.TimeUnit;

public final class MitigationTracker extends Tracker {
    private static final int HELD_LIMIT = 2000;
    private static final long UNSTABLE_MILLIS = 30000L;

    private final Deque<PacketWrapper<?>> held = new ArrayDeque<>();

    @Getter
    private volatile boolean releasing;
    private long unstableSince, delayedUntil, restrictedUntil;
    private int restrictedAttacks;

    public MitigationTracker(final PlayerData data) {
        super(data);
    }

    public void tick(final Channel channel) {
        channel.eventLoop().execute(() -> {
            this.data.getConnectionTracker().confirm(() -> {
            });
            this.checkStability();

            if (!this.isBlinking()) this.release();
        });
    }

    public boolean isHolding() {
        return !this.held.isEmpty();
    }

    public boolean isBlinking() {
        final Settings settings = SolarMain.get(Settings.class);

        return !settings.isBypassing(this.data.getPlayer())
                && this.data.getConnectionTracker().getExcessLatency() > this.data.getOverrides().getBlink().getBlinkMillis();
    }

    public void hold(final PacketWrapper<?> wrapper) {
        this.held.add(wrapper);

        if (this.held.size() > HELD_LIMIT) {
            if (this.data.haram("Timed out")) {
                this.held.clear();
            } else {
                this.release();
            }
        }
    }

    public void releaseAll() {
        final Object channel = PacketEvents.getAPI().getPlayerManager().getChannel(this.data.getPlayer());
        if (channel != null) ((Channel) channel).eventLoop().execute(this::release);
    }

    private void release() {
        this.releasing = true;

        try {
            while (!this.held.isEmpty()) {
                this.data.send(this.held.poll());
            }
        } finally {
            this.releasing = false;
        }
    }

    public boolean delay(final Channel channel, final PacketWrapper<?> wrapper) {
        final long now = System.currentTimeMillis();
        final long excess = this.data.getConnectionTracker().getExcessLatency();
        final long added = this.data.getOverrides().enforceLatency() && excess > 100L ? Math.min(500L, excess - 100L) : 0L;

        if (added == 0L && this.delayedUntil <= now) return false;

        this.delayedUntil = Math.max(this.delayedUntil, now + added);

        channel.eventLoop().schedule(() -> {
            if (channel.isActive()) {
                PacketEvents.getAPI().getPlayerManager().receivePacketSilently(this.data.getPlayer(), wrapper);
            }
        }, this.delayedUntil - now, TimeUnit.MILLISECONDS);

        return true;
    }

    public boolean shouldDropAttack() {
        return System.currentTimeMillis() < this.restrictedUntil && ++this.restrictedAttacks % 3 == 0;
    }

    public void restrict() {
        this.restrictedUntil = System.currentTimeMillis() + 5000L;
    }

    private void checkStability() {
        final int limit = this.data.getOverrides().unstableConnectionLimit();
        final long now = System.currentTimeMillis();

        if (limit <= 0 || this.data.getConnectionTracker().getCurrentLatency() <= limit) {
            this.unstableSince = 0L;
        } else if (this.unstableSince == 0L) {
            this.unstableSince = now;
        } else if (now - this.unstableSince > UNSTABLE_MILLIS) {
            this.unstableSince = now;
            this.data.haram("Unstable connection");
        }
    }
}
