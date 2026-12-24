package top.solar.anticheat.user.tracker.impl;

import lombok.Getter;
import org.bukkit.World;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.movement.collision.Box;
import top.solar.anticheat.movement.collision.CollisionWorld;
import top.solar.anticheat.movement.collision.impl.BukkitCollisionWorld;
import top.solar.anticheat.movement.collision.impl.PendingCollisionWorld;
import top.solar.anticheat.movement.emulation.MotionState;
import top.solar.anticheat.movement.emulation.MovementConditions;
import top.solar.anticheat.movement.emulation.MovementSearch;
import top.solar.anticheat.movement.emulation.MovementTarget;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.client.FlyingEvent;
import top.solar.anticheat.network.packet.server.BlockChangeEvent;
import top.solar.anticheat.network.packet.server.MultiBlockChangeEvent;
import top.solar.anticheat.network.packet.type.EffectType;
import top.solar.anticheat.server.config.Performance;
import top.solar.anticheat.server.config.Settings;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.user.exempt.ExemptType;
import top.solar.anticheat.user.tracker.Tracker;
import top.solar.anticheat.util.mcp.BlockPos;
import top.solar.anticheat.util.player.PlayerUtil;
import top.solar.anticheat.util.type.Motion;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

@Getter
public final class EmulationTracker extends Tracker {
    private static final double RESTING_MOTION = -0.08D * 0.9800000190734863D;
    private static final double SAME_HEIGHT = 1.0E-5D;
    private static final double UNREPORTED = 0.03D;
    private static final double ROUNDING = 1.0E-7D;
    private static final double UNCERTAIN_OFFSET = 0.125D;
    private static final int SETTLING_TICKS = 5;
    private static final int MAX_BRANCHES = 8;
    private static final ExemptType[] UNSIMULATED = {
            ExemptType.LIQUID, ExemptType.CLIMBABLE, ExemptType.WEB, ExemptType.SLIME, ExemptType.PISTON,
            ExemptType.FLIGHT, ExemptType.VEHICLE, ExemptType.BOAT, ExemptType.CHUNK, ExemptType.UNSTABLE_BOX
    };

    private final MovementSearch search = new MovementSearch();
    private final List<Consumer<Motion>> delayedVelocity = new ArrayList<>();

    private double distance = Double.MAX_VALUE;
    private double verticalDistance;
    private boolean jump;
    private double fallDistance;

    private volatile MotionState predicted;
    private MotionState state;
    private int matches;
    private volatile MotionState verified;
    private boolean afterTeleport;
    private int settlingTicks;
    private Step lastStep;
    private BukkitCollisionWorld cachedWorld;
    private int cacheAge;

    public EmulationTracker(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof BlockChangeEvent || event instanceof MultiBlockChangeEvent) this.invalidate();

        if (!(event instanceof FlyingEvent flying)) return;

        final PositionTracker position = this.data.getPositionTracker();

        if (this.state == null || position.isTeleported()) {
            this.reset(position, flying.isOnGround());
            return;
        }

        final Settings settings = SolarMain.get(Settings.class);
        final CollisionWorld world = this.world(settings);
        final MovementTarget target = new MovementTarget(position.getX(), position.getY(), position.getZ(),
                flying.isMoving(), flying.isOnGround());

        final MovementSearch.Result result = this.emulate(world, target, settings.getPerformance());
        final MotionState closest = result.state();
        final boolean matched = target.matches(result.error());

        this.predicted = closest;
        this.jump = result.input().jump();
        this.distance = flying.isMoving() ? target.horizontalError(closest) : 0.0D;
        this.verticalDistance = Math.abs(closest.y() - position.getY());
        this.state = matched ? closest : this.resync(world, target, closest);
        this.matches = matched ? this.matches + 1 : 0;
        this.settle(matched);
        this.afterTeleport = false;

        if (this.matches >= 2 || this.data.getExemptTracker().isExempt(UNSIMULATED)) this.verified = this.state;

        if (closest.onGround() && flying.isOnGround()) {
            this.fallDistance = 0.0D;
        } else if (position.getDeltaY() < 0.0D) {
            this.fallDistance -= position.getDeltaY();
        }
    }

    public boolean isReliable() {
        return !this.data.getExemptTracker().isExempt(UNSIMULATED)
                && !this.data.getExemptTracker().isExempt(ExemptType.JOIN, ExemptType.TELEPORT, ExemptType.CHUNK_LOADING);
    }

    public boolean isUncertain() {
        return !this.data.getPositionTracker().isPosition() || this.data.getExemptTracker().isExempt(ExemptType.SLOW);
    }

    public boolean isHorizontalInvalid() {
        final double limit = this.offset() + (this.isUncertain() ? UNCERTAIN_OFFSET - UNREPORTED : 0.0D);

        return this.distance > limit * limit;
    }

    public boolean isVerticalInvalid() {
        return this.verticalDistance > this.offset();
    }

    public boolean isNearPendingBlock() {
        return this.predicted != null && !this.data.getPendingBlockTracker().near(this.predicted.box()).isEmpty();
    }

    public boolean isSettling() {
        return this.settlingTicks > 0;
    }

    public void invalidate() {
        this.cachedWorld = null;
    }

    private double offset() {
        return this.data.getOverrides().getMovement().getOffset()
                + (this.isUncertain() || this.isSettling() ? UNREPORTED : 0.0D);
    }

    private void reset(final PositionTracker position, final boolean onGround) {
        this.state = new MotionState(Box.of(position.getX(), position.getY(), position.getZ()),
                0.0D, 0.0D, 0.0D, onGround, 0);
        this.predicted = this.state;
        this.verified = this.state;
        this.matches = 0;
        this.settlingTicks = 0;
        this.distance = 0.0D;
        this.verticalDistance = 0.0D;
        this.fallDistance = 0.0D;
        this.delayedVelocity.clear();
        this.lastStep = null;
        this.afterTeleport = true;
    }

    private MovementSearch.Result emulate(final CollisionWorld world, final MovementTarget target,
                                          final Performance performance) {
        final MovementConditions conditions = this.conditions();
        final List<Consumer<Motion>> velocity = List.copyOf(this.data.getVelocityTracker().getActions());
        final boolean wasDelayed = !this.delayedVelocity.isEmpty();

        final MotionState start = this.accelerate(this.accelerate(this.state, this.delayedVelocity), velocity);
        this.delayedVelocity.clear();

        final Step previous = this.lastStep;
        this.lastStep = new Step(start, world, target, conditions);

        MovementSearch.Result best = this.search.closest(start, world, target, conditions, performance);
        if (target.matches(best.error()) || this.data.getExemptTracker().isExempt(UNSIMULATED)) return best;

        final MotionState shrunk = this.shrink(start);
        final List<Attempt> attempts = this.alternatives(shrunk, world, target, best.state(), !velocity.isEmpty() || wasDelayed);
        if (previous != null && previous.target().moving()) {
            for (final MotionState branch : this.search.matching(this.shrink(previous.start()), previous.world(), previous.target(),
                    previous.conditions(), performance, MAX_BRANCHES)) {
                attempts.add(new Attempt(this.accelerate(branch, velocity), world));
            }
        }

        for (final Attempt attempt : attempts) {
            final MovementSearch.Result result = this.search.closest(attempt.start(), attempt.world(), target, conditions, performance);
            if (target.matches(result.error())) {
                this.lastStep = new Step(attempt.start(), attempt.world(), target, conditions);
                return result;
            }
            if (result.error() < best.error()) best = result;
        }

        if (!velocity.isEmpty() && !wasDelayed) {
            final MovementSearch.Result result = this.search.closest(this.state, world, target, conditions, performance);

            if (result.error() < best.error()) {
                this.delayedVelocity.addAll(velocity);
                return result;
            }
        }

        return best;
    }

    private List<Attempt> alternatives(final MotionState start, final CollisionWorld world, final MovementTarget target,
                                       final MotionState closest, final boolean accelerated) {
        final List<Attempt> attempts = new ArrayList<>();
        final Set<BlockPos> pending = this.data.getPendingBlockTracker().near(start.box());

        attempts.add(new Attempt(start, world));
        if (this.afterTeleport) attempts.add(new Attempt(start.withGround(!start.onGround()), world));

        if (!pending.isEmpty()) {
            attempts.add(new Attempt(start, new PendingCollisionWorld(world, pending, true)));
            attempts.add(new Attempt(start, new PendingCollisionWorld(world, pending, false)));
        }

        if (this.isSettling() && !accelerated) {
            for (int axes = 1; axes < 8; axes++) attempts.add(new Attempt(this.collide(start, axes), world));
        }

        if (this.isUncertain() && Math.abs(closest.y() - target.y()) > UNREPORTED) {
            for (int corner = 0; corner < 4; corner++) {
                final double x = (corner & 1) == 0 ? UNREPORTED : -UNREPORTED;
                final double z = (corner & 2) == 0 ? UNREPORTED : -UNREPORTED;
                attempts.add(new Attempt(start.withBox(start.box().offset(x, 0.0D, z)), world));
            }
        }

        return attempts;
    }

    private MotionState shrink(final MotionState state) {
        return state.withBox(state.box().shrink(ROUNDING));
    }

    private MotionState collide(final MotionState state, final int axes) {
        return state.withMotion((axes & 1) != 0 ? 0.0D : state.motionX(), (axes & 2) != 0 ? RESTING_MOTION : state.motionY(),
                (axes & 4) != 0 ? 0.0D : state.motionZ());
    }

    private void settle(final boolean matched) {
        if (matched) {
            this.settlingTicks = 0;
        } else if (this.isUncertain()) {
            this.settlingTicks = SETTLING_TICKS;
        } else if (this.isSettling()) {
            --this.settlingTicks;
        }
    }

    private MovementConditions conditions() {
        final ActionTracker actions = this.data.getActionTracker();
        final AttributeTracker attributes = this.data.getAttributeTracker();

        return new MovementConditions(this.data.getRotationTracker().getYaw(),
                PlayerUtil.getAttributeSpeed(this.data, false), PlayerUtil.getAttributeSpeed(this.data, true),
                attributes.getPotionLevel(EffectType.JUMP_BOOST), actions.isSneaking(), actions.isSlowingHit(),
                attributes.allowsGroundSpeed(false, true), attributes.allowsGroundSpeed(true, false));
    }

    private MotionState accelerate(final MotionState state, final List<Consumer<Motion>> actions) {
        if (actions.isEmpty()) return state;

        final Motion motion = new Motion(state.motionX(), state.motionY(), state.motionZ());
        actions.forEach(action -> action.accept(motion));

        return state.withMotion(motion.getX().get(), motion.getY().get(), motion.getZ().get());
    }

    private BukkitCollisionWorld world(final Settings settings) {
        final World current = this.data.getPlayer().getWorld();

        if (this.cachedWorld == null || !settings.isWorldCache() || ++this.cacheAge > 5
                || !this.cachedWorld.getWorld().equals(current)) {
            this.cachedWorld = new BukkitCollisionWorld(current);
            this.cacheAge = 0;
        }

        return this.cachedWorld;
    }

    private MotionState resync(final CollisionWorld world, final MovementTarget target, final MotionState closest) {
        final PositionTracker position = this.data.getPositionTracker();
        final Box box = Box.of(target.x(), target.y(), target.z());
        final boolean grounded = target.onGround() && (closest.onGround() || this.isSupported(world, box));
        final double predictedY = grounded ? RESTING_MOTION : closest.motionY();

        if (this.isReliable() && !this.isUncertain() && !this.isSettling()) {
            return new MotionState(box, closest.motionX(), predictedY, closest.motionZ(), grounded, closest.jumpTicks());
        }

        final float friction = position.isLastOnGround()
                ? world.slipperiness(position.getLastX(), position.getLastY(), position.getLastZ()) * 0.91F
                : 0.91F;
        final double motionY = grounded || this.verticalDistance < SAME_HEIGHT
                ? predictedY : (position.getDeltaY() - 0.08D) * 0.9800000190734863D;

        final double drag = friction * Math.pow(0.4D, world.soulSand(box));

        return new MotionState(box, position.getDeltaX() * drag, motionY, position.getDeltaZ() * drag,
                grounded, this.state.jumpTicks());
    }

    private boolean isSupported(final CollisionWorld world, final Box box) {
        final Box feet = new Box(box.minX() + ROUNDING, box.minY() - UNREPORTED - ROUNDING, box.minZ() + ROUNDING,
                box.maxX() - ROUNDING, box.minY(), box.maxZ() - ROUNDING);
        final Set<BlockPos> pending = this.data.getPendingBlockTracker().near(box);

        return !world.boxes(feet).isEmpty()
                || !pending.isEmpty() && !new PendingCollisionWorld(world, pending, true).boxes(feet).isEmpty();
    }

    private record Attempt(MotionState start, CollisionWorld world) {
    }

    private record Step(MotionState start, CollisionWorld world, MovementTarget target, MovementConditions conditions) {
    }
}
