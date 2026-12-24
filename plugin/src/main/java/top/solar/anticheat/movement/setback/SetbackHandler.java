package top.solar.anticheat.movement.setback;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.check.Category;
import top.solar.anticheat.movement.collision.Box;
import top.solar.anticheat.movement.collision.CollisionWorld;
import top.solar.anticheat.movement.collision.impl.BukkitCollisionWorld;
import top.solar.anticheat.movement.emulation.MotionState;
import top.solar.anticheat.movement.emulation.MovementContext;
import top.solar.anticheat.movement.emulation.MovementInput;
import top.solar.anticheat.movement.emulation.MovementSimulator;
import top.solar.anticheat.network.packet.type.EffectType;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.user.tracker.impl.VelocityTracker;
import top.solar.anticheat.util.math.client.impl.VanillaMath;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public final class SetbackHandler {
    private static final int MAX_TICKS = 100;
    private static final double MIN_HORIZONTAL = 0.03D;
    private static final long TICK_NANOS = 50_000_000L;
    private static final int LATE_TICKS = 5;
    private static final int EARLY_TICKS = 2;

    private final PlayerData data;
    private final AtomicBoolean active = new AtomicBoolean();

    private final AtomicInteger packets = new AtomicInteger();
    private Sequence sequence;
    private long startNanos;
    private int ticks;

    public SetbackHandler(final PlayerData data) {
        this.data = data;
    }

    public boolean isActive() {
        return this.active.get();
    }

    public void handleFlying() {
        if (!this.isActive() || this.data.getPositionTracker().isTeleported()) return;

        this.packets.incrementAndGet();
        Bukkit.getScheduler().runTask(SolarMain.get().getPlugin(), this::advance);
    }

    public boolean handles(final Category category) {
        return (category == Category.MOVEMENT || category == Category.VELOCITY || category == Category.GROUND_SPOOF)
                && this.data.getVersion().isLegacyClient()
                && SolarMain.get().getPlugin().getConfig().getBoolean("setbacks", true);
    }

    public void request(final Category category) {
        final MotionState predicted = this.data.getEmulationTracker().getPredicted();
        final MotionState verified = this.data.getEmulationTracker().getVerified();
        final VelocityTracker.Origin origin = this.data.getVelocityTracker().getOrigin();

        if (predicted == null || verified == null || category == Category.VELOCITY && origin == null) return;
        if (!this.active.compareAndSet(false, true)) return;

        final Sequence next = switch (category) {
            case VELOCITY -> this.velocity(origin);
            case GROUND_SPOOF -> this.fall(predicted.withMotion(0.0D, predicted.motionY(), 0.0D), true);
            default -> this.fall(verified.withMotion(0.0D, 0.0D, 0.0D), false);
        };

        Bukkit.getScheduler().runTask(SolarMain.get().getPlugin(), () -> this.start(next));
    }

    private void start(final Sequence next) {
        this.sequence = next;
        this.startNanos = System.nanoTime();
        this.ticks = 0;
        this.packets.set(0);
        this.advance();

        new BukkitRunnable() {
            @Override
            public void run() {
                if (SetbackHandler.this.sequence == next) SetbackHandler.this.advance();
                if (SetbackHandler.this.sequence != next) this.cancel();
            }
        }.runTaskTimer(SolarMain.get().getPlugin(), 1L, 1L);
    }

    private void advance() {
        if (this.sequence == null) return;

        if (!this.data.getPlayer().isOnline() || this.data.isRemoved()) {
            this.stop();
            return;
        }

        final int elapsed = (int) ((System.nanoTime() - this.startNanos) / TICK_NANOS);
        final int paced = Math.max(elapsed - LATE_TICKS, Math.min(this.packets.get(), elapsed + EARLY_TICKS));
        final int due = 1 + Math.max(paced, 0);

        if (this.ticks >= due) return;

        boolean done = false;
        while (this.ticks < due && !done) {
            done = this.sequence.tick(this.ticks++) || this.ticks >= MAX_TICKS;
        }

        this.teleport(this.sequence.state());

        if (done) {
            this.sequence.finish();
            this.sequence = null;
            this.data.getConnectionTracker().confirm(() -> this.active.set(false));
        }
    }

    private void stop() {
        this.sequence = null;
        this.active.set(false);
    }

    private Sequence velocity(final VelocityTracker.Origin origin) {
        final int elapsed = this.data.getVelocityTracker().getTicksSinceVelocity();

        return new Sequence() {
            private MotionState state = new MotionState(Box.of(origin.x(), origin.y(), origin.z()),
                    origin.motionX(), origin.motionY(), origin.motionZ(), origin.onGround(), 0);

            @Override
            public MotionState state() {
                return this.state;
            }

            @Override
            public boolean tick(final int index) {
                final int steps = index == 0 ? Math.max(elapsed, 1) : 1;

                for (int i = 0; i < steps; i++) this.state = SetbackHandler.this.simulate(this.state);

                return Math.hypot(this.state.motionX(), this.state.motionZ()) < MIN_HORIZONTAL;
            }
        };
    }

    private Sequence fall(final MotionState start, final boolean damage) {
        final double fallen = this.data.getEmulationTracker().getFallDistance();

        return new Sequence() {
            private MotionState state = start;

            @Override
            public MotionState state() {
                return this.state;
            }

            @Override
            public boolean tick(final int index) {
                if (index > 0) this.state = SetbackHandler.this.simulate(this.state);

                return this.state.onGround();
            }

            @Override
            public void finish() {
                if (damage && this.state.onGround()) {
                    SetbackHandler.this.damage(fallen + Math.max(start.y() - this.state.y(), 0.0D));
                }
            }
        };
    }

    private MotionState simulate(final MotionState state) {
        final CollisionWorld world = new BukkitCollisionWorld(this.data.getPlayer().getWorld());
        if (!world.isLoaded(state.x() + state.motionX(), state.z() + state.motionZ()))
            return state.withMotion(0.0D, 0.0D, 0.0D);

        return MovementSimulator.tick(state, MovementInput.NONE,
                new MovementContext(world, new VanillaMath(), 0.0F, 0.1F, 0));
    }

    private void teleport(final MotionState state) {
        final Player player = this.data.getPlayer();
        final Location current = player.getLocation();

        player.teleport(new Location(player.getWorld(), state.x(), state.y(), state.z(), current.getYaw(), current.getPitch()));
    }

    private void damage(final double distance) {
        final int damage = (int) Math.ceil(distance - 3.0D
                - this.data.getAttributeTracker().getPotionLevel(EffectType.JUMP_BOOST));

        if (damage > 0) this.data.getPlayer().damage(damage);
    }

    private interface Sequence {
        MotionState state();

        boolean tick(int index);

        default void finish() {
        }
    }
}
