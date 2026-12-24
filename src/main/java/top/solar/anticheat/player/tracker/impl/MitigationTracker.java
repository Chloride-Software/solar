package top.solar.anticheat.player.tracker.impl;

import java.util.concurrent.TimeUnit;

import lombok.Getter;
import io.netty.channel.Channel;
import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.wrapper.PacketWrapper;
import org.bukkit.Material;

import java.util.ArrayDeque;
import java.util.Deque;

import top.solar.anticheat.SolarMain;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.network.event.packet.client.BlockDigEvent;
import top.solar.anticheat.network.event.packet.client.BlockPlaceEvent;
import top.solar.anticheat.network.event.packet.client.FlyingEvent;
import top.solar.anticheat.network.event.packet.client.HeldItemEvent;
import top.solar.anticheat.network.event.packet.client.UseItemEvent;
import top.solar.anticheat.network.event.type.DigAction;
import top.solar.anticheat.network.event.type.EffectType;
import top.solar.anticheat.network.event.type.Face;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.player.exempt.ExemptType;
import top.solar.anticheat.player.tracker.Tracker;
import top.solar.anticheat.server.alert.AlertManager;
import top.solar.anticheat.server.config.Settings;

public final class MitigationTracker extends Tracker {
    private static final int HELD_LIMIT = 2000;
    private static final long UNSTABLE_MILLIS = 30000L;

    private final Deque<PacketWrapper<?>> held = new ArrayDeque<>();
    private final Deque<Long> leftClicks = new ArrayDeque<>();
    private final Deque<Long> rightClicks = new ArrayDeque<>();

    @Getter
    private volatile boolean releasing, usingItem, slowdownIgnored;
    private long unstableSince, delayedUntil, restrictedUntil;
    private int fastTicks, restrictedAttacks;

    public MitigationTracker(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof BlockPlaceEvent place) {
            if (place.getFace() == Face.OTHER) this.usingItem = this.holdingUsable();
        } else if (event instanceof UseItemEvent) {
            this.usingItem = this.holdingUsable();
        } else if (event instanceof HeldItemEvent) {
            this.usingItem = false;
        } else if (event instanceof BlockDigEvent dig) {
            if (dig.getAction() == DigAction.RELEASE_USE_ITEM) this.usingItem = false;
        }
    }

    @Override
    public void handlePost(final AcPacketEvent event) {
        if (!(event instanceof FlyingEvent)) return;

        final boolean sneaking = this.data.getActionTracker().isSneaking();
        final double limit = sneaking ? 0.1D : 0.18D + this.data.getAttributeTracker().getPotionLevel(
                EffectType.SPEED) * 0.04D;
        final boolean fast = this.usingItem
                && !this.data.getExemptTracker().isExempt(ExemptType.ICE, ExemptType.SLIME)
                && this.data.getPositionTracker().isOnGround()
                && this.data.getPositionTracker().isLastOnGround()
                && this.data.getVelocityTracker().getTicksSinceVelocity() > 20
                && this.data.getPositionTracker().getDeltaXZ() > limit;

        this.fastTicks = fast ? this.fastTicks + 1 : 0;
        this.slowdownIgnored = SolarMain.get(Settings.class).isPreventNoSlowdown() && this.fastTicks > 5;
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
                && this.data.getConnectionTracker().getExcessLatency() > settings.getBlinkTolerance().getBlinkMillis();
    }

    public void hold(final PacketWrapper<?> wrapper) {
        this.held.add(wrapper);

        if (this.held.size() > HELD_LIMIT) {
            this.held.clear();
            this.data.haram("Timed out");
        }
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
        final Settings settings = SolarMain.get(Settings.class);
        final long now = System.currentTimeMillis();
        final long excess = this.data.getConnectionTracker().getExcessLatency();
        final long added = settings.isEnforceLatency() && excess > 100L ? Math.min(500L, excess - 100L) : 0L;

        if (added == 0L && this.delayedUntil <= now) return false;


        this.delayedUntil = Math.max(this.delayedUntil, now + added);

        channel.eventLoop().schedule(() -> {
            if (channel.isActive()) {
                PacketEvents.getAPI().getPlayerManager().receivePacketSilently(this.data.getPlayer(), wrapper);
            }
        }, this.delayedUntil - now, TimeUnit.MILLISECONDS);

        return true;
    }

    public boolean limitAttack() {
        final Settings settings = SolarMain.get(Settings.class);

        if (this.exceeds(this.leftClicks, settings.getCpsLimit())) {
            this.notifyMitigation("Click per second limit (Left)");
            return true;
        }

        if (System.currentTimeMillis() < this.restrictedUntil && ++this.restrictedAttacks % 3 == 0) {
            return true;
        }

        return false;
    }

    public boolean limitUse() {
        if (!this.exceeds(this.rightClicks, SolarMain.get(Settings.class).getRightCpsLimit())) return false;

        this.notifyMitigation("Click per second limit (Right)");

        return true;
    }

    public void restrict() {
        this.restrictedUntil = System.currentTimeMillis() + 5000L;
    }

    public void notifyMitigation(final String type) {
        SolarMain.get(AlertManager.class).handleMitigation(this.data, type);
    }

    private boolean exceeds(final Deque<Long> clicks, final double limit) {
        final long now = System.currentTimeMillis();

        while (!clicks.isEmpty() && now - clicks.peek() >= 1000L) {
            clicks.poll();
        }

        if (clicks.size() >= limit) return true;

        clicks.add(now);

        return false;
    }

    private void checkStability() {
        final int limit = SolarMain.get(Settings.class).getUnstableConnectionLimit();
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

    private boolean holdingUsable() {
        final Material material = this.data.getPlayer().getItemInHand().getType();
        final String name = material.name();

        return material.isEdible() || name.endsWith("_SWORD") || name.equals("BOW") || name.equals("POTION");
    }
}
