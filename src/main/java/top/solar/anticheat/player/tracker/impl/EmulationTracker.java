package top.solar.anticheat.player.tracker.impl;

import top.solar.anticheat.network.event.packet.server.MultiBlockChangeEvent;
import top.solar.anticheat.network.event.packet.server.BlockChangeEvent;
import org.bukkit.World;
import top.solar.anticheat.server.config.Performance;
import top.solar.anticheat.server.config.Settings;
import top.solar.anticheat.SolarMain;
import lombok.Getter;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.network.event.packet.client.FlyingEvent;
import top.solar.anticheat.network.event.type.EffectType;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.player.tracker.Tracker;
import top.solar.anticheat.movement.emulation.Box;
import top.solar.anticheat.movement.emulation.BukkitCollisionWorld;
import top.solar.anticheat.movement.emulation.CollisionWorld;
import top.solar.anticheat.movement.emulation.MotionState;
import top.solar.anticheat.movement.emulation.MovementContext;
import top.solar.anticheat.movement.emulation.MovementInput;
import top.solar.anticheat.movement.emulation.MovementSimulator;
import top.solar.anticheat.player.exempt.ExemptType;
import top.solar.anticheat.util.math.client.ClientMath;
import top.solar.anticheat.util.math.client.impl.OptifineMath;
import top.solar.anticheat.util.math.client.impl.VanillaMath;
import top.solar.anticheat.util.player.PlayerUtil;
import top.solar.anticheat.util.type.Motion;

@Getter
public final class EmulationTracker extends Tracker {
    private static final double MATCH = 1.0E-10D;
    private static final ClientMath[] MATHS = {new VanillaMath(), new OptifineMath()};

    private Motion motion = new Motion();
    private double distance = Double.MAX_VALUE;
    private boolean jump;
    private double fallDistance;

    private volatile MotionState predicted;
    private MotionState state;
    private int matches;
    private volatile MotionState verified;
    private int math;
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
            this.state = new MotionState(Box.of(position.getX(), position.getY(), position.getZ()),
                    0.0D, 0.0D, 0.0D, flying.isOnGround(), 0);
            this.predicted = this.state;
            this.verified = this.state;
            this.distance = 0.0D;
            this.fallDistance = 0.0D;
            return;
        }

        final Settings settings = SolarMain.get(Settings.class);
        final CollisionWorld world = this.world(settings);
        final Performance performance = settings.getPerformance();
        final int maths = performance == Performance.PERFORMANT ? 1 : MATHS.length;
        final Motion start = new Motion(this.state.motionX(), this.state.motionY(), this.state.motionZ());
        this.data.getVelocityTracker().getActions().forEach(action -> action.accept(start));
        final MotionState from = this.state.withMotion(start.getX().get(), start.getY().get(), start.getZ().get());

        final boolean sneaking = this.data.getActionTracker().isSneaking();
        final boolean attacked = this.data.getActionTracker().getHits() > 0;
        final float yaw = this.data.getRotationTracker().getYaw();
        final int jumpBoost = this.data.getAttributeTracker().getPotionLevel(EffectType.JUMP_BOOST);

        MotionState best = null;
        MovementInput bestInput = null;
        int bestMath = this.math;
        double bestError = Double.MAX_VALUE;

        search:
        for (int m = 0; m < maths; m++) {
            final int index = (this.math + m) % MATHS.length;

            for (int bits = 0; bits < 32; bits++) {
                final boolean sprint = (bits & 1) != 0;
                final boolean jumping = (bits & 2) != 0;
                final boolean using = (bits & 4) != 0;
                final boolean attack = (bits & 8) != 0;

                final boolean lastSprint = (bits & 16) != 0;

                if (attack && !attacked) continue;
                if (performance != Performance.NONE && jumping && !from.onGround()) continue;
                if (performance == Performance.PERFORMANT && lastSprint != sprint) continue;

                final MovementContext context = new MovementContext(world, MATHS[index], yaw,
                        PlayerUtil.getAttributeSpeed(this.data, lastSprint), jumpBoost);

                for (int forward = -1; forward < 2; forward++) {
                    for (int strafe = -1; strafe < 2; strafe++) {
                        if (sprint && forward <= 0) continue;

                        final MovementInput input = new MovementInput(forward, strafe, sprint, lastSprint,
                                jumping, using, sneaking, attack);
                        final MotionState result = MovementSimulator.tick(from, input, context);
                        final double error = this.error(result, flying);

                        if (error < bestError) {
                            best = result;
                            bestInput = input;
                            bestMath = index;
                            bestError = error;
                            if (error < 1.0E-20D) break search;
                        }
                    }
                }
            }
        }

        this.predicted = best;
        this.motion = new Motion(best.x() - this.state.x(), 0.0D, best.z() - this.state.z());
        this.jump = bestInput.jump();
        this.math = bestMath;

        this.distance = flying.isMoving()
                ? Math.pow(best.x() - position.getX(), 2) + Math.pow(best.z() - position.getZ(), 2)
                : 0.0D;

        // The client does not send moves under 0.03, so keep our own state for those ticks
        final boolean matched = flying.isMoving() ? bestError < MATCH : bestError <= 0.03D * 0.03D;
        this.state = matched ? best : this.resync(world, flying);

        // Only two matches in a row move the setback point, unless we cannot simulate where the player is
        this.matches = matched ? this.matches + 1 : 0;
        if (this.matches >= 2 || this.data.getExemptTracker().isExempt(ExemptType.LIQUID, ExemptType.CLIMBABLE,
                ExemptType.WEB, ExemptType.FLIGHT, ExemptType.VEHICLE, ExemptType.SLIME, ExemptType.PISTON,
                ExemptType.SOUL_SAND, ExemptType.ICE, ExemptType.CHUNK)) {
            this.verified = this.state;
        }

        if (best.onGround() && flying.isOnGround()) {
            this.fallDistance = 0.0D;
        } else if (position.getDeltaY() < 0.0D) {
            this.fallDistance -= position.getDeltaY();
        }
    }

    public void invalidate() {
        this.cachedWorld = null;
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

    private double error(final MotionState result, final FlyingEvent flying) {
        final PositionTracker position = this.data.getPositionTracker();
        final double x = result.x() - position.getX();
        final double y = result.y() - position.getY();
        final double z = result.z() - position.getZ();
        final double ground = result.onGround() == flying.isOnGround() ? 0.0D : 1.0E-12D;

        return x * x + y * y + z * z + ground;
    }

    private MotionState resync(final CollisionWorld world, final FlyingEvent flying) {
        final PositionTracker position = this.data.getPositionTracker();
        final boolean onGround = flying.isOnGround();
        final float friction = position.isLastOnGround()
                ? world.slipperiness(position.getLastX(), position.getLastY(), position.getLastZ()) * 0.91F
                : 0.91F;
        final double motionY = onGround ? 0.0D : position.getDeltaY();

        return new MotionState(Box.of(position.getX(), position.getY(), position.getZ()),
                position.getDeltaX() * friction,
                (motionY - 0.08D) * 0.9800000190734863D,
                position.getDeltaZ() * friction,
                onGround, this.state.jumpTicks());
    }
}
