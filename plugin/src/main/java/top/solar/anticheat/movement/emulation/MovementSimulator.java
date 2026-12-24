package top.solar.anticheat.movement.emulation;

import lombok.experimental.UtilityClass;
import top.solar.anticheat.movement.collision.Box;
import top.solar.anticheat.movement.collision.CollisionWorld;
import top.solar.anticheat.util.mcp.MathHelper;

import java.util.List;

@UtilityClass
public class MovementSimulator {
    private final double STEP_HEIGHT = 0.6F;

    public MotionState tick(final MotionState state, final MovementInput input, final MovementContext context) {
        double motionX = state.motionX(), motionY = state.motionY(), motionZ = state.motionZ();
        int jumpTicks = Math.max(state.jumpTicks() - 1, 0);

        if (input.attack()) {
            motionX *= 0.6D;
            motionZ *= 0.6D;
        }

        if (Math.abs(motionX) < 0.005D) motionX = 0.0D;
        if (Math.abs(motionY) < 0.005D) motionY = 0.0D;
        if (Math.abs(motionZ) < 0.005D) motionZ = 0.0D;

        float forward = input.forward();
        float strafe = input.strafe();

        if (input.sneak()) {
            forward = (float) ((double) forward * 0.3D);
            strafe = (float) ((double) strafe * 0.3D);
        }

        if (input.using()) {
            forward *= 0.2F;
            strafe *= 0.2F;
        }

        if (!input.jump()) {
            jumpTicks = 0;
        } else if (state.onGround() && jumpTicks == 0) {
            motionY = 0.42F;
            if (context.jumpBoost() > 0) motionY += (float) context.jumpBoost() * 0.1F;

            if (input.sprint()) {
                final float radians = context.yaw() * 0.017453292F;
                motionX -= context.math().sin(radians) * 0.2F;
                motionZ += context.math().cos(radians) * 0.2F;
            }

            jumpTicks = 10;
        }

        forward *= 0.98F;
        strafe *= 0.98F;

        float friction = 0.91F;
        if (state.onGround()) {
            friction = context.world().slipperiness(state.x(), state.y(), state.z()) * 0.91F;
        }

        final float acceleration = state.onGround()
                ? context.moveSpeed() * (0.16277136F / (friction * friction * friction))
                : input.lastSprint() ? (float) ((double) 0.02F + (double) 0.02F * 0.3D) : 0.02F;

        float length = strafe * strafe + forward * forward;
        if (length >= 1.0E-4F) {
            length = Math.max(MathHelper.sqrt_float(length), 1.0F);
            length = acceleration / length;
            strafe *= length;
            forward *= length;

            final float sin = context.math().sin(context.yaw() * (float) Math.PI / 180.0F);
            final float cos = context.math().cos(context.yaw() * (float) Math.PI / 180.0F);
            motionX += strafe * cos - forward * sin;
            motionZ += forward * cos + strafe * sin;
        }

        return move(state, motionX, motionY, motionZ, jumpTicks, input.sneak(), context.world());
    }

    private MotionState move(final MotionState state, double motionX, double motionY, double motionZ,
                             final int jumpTicks, final boolean sneaking, final CollisionWorld world) {
        final Box start = state.box();
        double x = motionX, z = motionZ;

        if (state.onGround() && sneaking) {
            while (x != 0.0D && world.boxes(start.offset(x, -1.0D, 0.0D)).isEmpty()) x = shrink(x);
            while (z != 0.0D && world.boxes(start.offset(0.0D, -1.0D, z)).isEmpty()) z = shrink(z);
            while (x != 0.0D && z != 0.0D && world.boxes(start.offset(x, -1.0D, z)).isEmpty()) {
                x = shrink(x);
                z = shrink(z);
            }
        }

        final List<Box> boxes = world.boxes(start.extend(x, motionY, z));
        Box box = start;

        double movedY = motionY;
        for (final Box other : boxes) movedY = other.clipY(box, movedY);
        box = box.offset(0.0D, movedY, 0.0D);

        final boolean landed = state.onGround() || motionY != movedY && motionY < 0.0D;

        double movedX = x;
        for (final Box other : boxes) movedX = other.clipX(box, movedX);
        box = box.offset(movedX, 0.0D, 0.0D);

        double movedZ = z;
        for (final Box other : boxes) movedZ = other.clipZ(box, movedZ);
        box = box.offset(0.0D, 0.0D, movedZ);

        if (landed && (x != movedX || z != movedZ)) {
            final Step first = step(start, x, z, world, true);
            final Step second = step(start, x, z, world, false);
            final Step best = first.distance() > second.distance() ? first : second;

            if (best.distance() > movedX * movedX + movedZ * movedZ) {
                box = best.box();
                movedX = best.x();
                movedZ = best.z();
                movedY = -best.height();
                for (final Box other : best.boxes()) movedY = other.clipY(box, movedY);
                box = box.offset(0.0D, movedY, 0.0D);
            }
        }

        final boolean onGround = motionY != movedY && motionY < 0.0D;

        if (x != movedX) motionX = 0.0D;
        if (z != movedZ) motionZ = 0.0D;
        if (motionY != movedY) motionY = 0.0D;

        for (int i = world.soulSand(box); i > 0; i--) {
            motionX *= 0.4D;
            motionZ *= 0.4D;
        }

        float friction = 0.91F;
        if (state.onGround()) {
            friction = world.slipperiness(state.x(), state.y(), state.z()) * 0.91F;
        }

        motionY -= 0.08D;
        motionY *= 0.9800000190734863D;
        motionX *= friction;
        motionZ *= friction;

        return new MotionState(box, motionX, motionY, motionZ, onGround, jumpTicks);
    }

    private Step step(final Box start, final double x, final double z, final CollisionWorld world, final boolean expanded) {
        final List<Box> boxes = world.boxes(start.extend(x, STEP_HEIGHT, z));
        final Box probe = expanded ? start.extend(x, 0.0D, z) : start;

        double height = STEP_HEIGHT;
        for (final Box other : boxes) height = other.clipY(probe, height);
        Box box = start.offset(0.0D, height, 0.0D);

        double movedX = x;
        for (final Box other : boxes) movedX = other.clipX(box, movedX);
        box = box.offset(movedX, 0.0D, 0.0D);

        double movedZ = z;
        for (final Box other : boxes) movedZ = other.clipZ(box, movedZ);
        box = box.offset(0.0D, 0.0D, movedZ);

        return new Step(box, movedX, movedZ, height, boxes);
    }

    private double shrink(final double value) {
        if (value < 0.05D && value >= -0.05D) return 0.0D;

        return value > 0.0D ? value - 0.05D : value + 0.05D;
    }

    private record Step(Box box, double x, double z, double height, List<Box> boxes) {
        double distance() {
            return this.x * this.x + this.z * this.z;
        }
    }
}
