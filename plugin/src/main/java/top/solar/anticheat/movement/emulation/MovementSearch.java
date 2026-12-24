package top.solar.anticheat.movement.emulation;

import top.solar.anticheat.movement.collision.CollisionWorld;
import top.solar.anticheat.server.config.Performance;
import top.solar.anticheat.util.math.client.ClientMath;
import top.solar.anticheat.util.math.client.impl.OptifineMath;
import top.solar.anticheat.util.math.client.impl.VanillaMath;

import java.util.LinkedHashSet;
import java.util.Set;

public final class MovementSearch {
    private static final double EXACT = 1.0E-20D;
    private static final ClientMath[] MATHS = {new VanillaMath(), new OptifineMath()};

    private int math;

    public Result closest(final MotionState from, final CollisionWorld world, final MovementTarget target,
                          final MovementConditions conditions, final Performance performance) {
        final Result[] best = new Result[1];

        this.explore(from, world, conditions, performance, (state, input, index) -> {
            final double error = target.error(state);
            if (best[0] != null && error >= best[0].error()) return true;

            best[0] = new Result(state, input, error);
            this.math = index;

            return error >= EXACT;
        });

        return best[0];
    }

    public Set<MotionState> matching(final MotionState from, final CollisionWorld world, final MovementTarget target,
                                     final MovementConditions conditions, final Performance performance, final int limit) {
        final Set<MotionState> states = new LinkedHashSet<>();

        this.explore(from, world, conditions, performance, (state, input, index) -> {
            if (target.matches(target.error(state))) states.add(state);

            return states.size() < limit;
        });

        return states;
    }

    private void explore(final MotionState from, final CollisionWorld world, final MovementConditions conditions,
                         final Performance performance, final Visitor visitor) {
        final int maths = performance == Performance.PERFORMANT ? 1 : MATHS.length;
        final int preferred = this.math;

        for (int m = 0; m < maths; m++) {
            final int index = (preferred + m) % MATHS.length;

            for (int bits = 0; bits < 32; bits++) {
                final boolean sprint = (bits & 1) != 0;
                final boolean jumping = (bits & 2) != 0;
                final boolean using = (bits & 4) != 0;
                final boolean attack = (bits & 8) != 0;
                final boolean boosted = (bits & 16) != 0;

                if (attack && !conditions.attacked()) continue;
                if (from.onGround() && !conditions.allowsGroundSpeed(sprint, boosted)) continue;
                if (performance != Performance.NONE && jumping && !from.onGround()) continue;
                if (performance == Performance.PERFORMANT && boosted != sprint) continue;

                final MovementContext context = new MovementContext(world, MATHS[index], conditions.yaw(),
                        conditions.speed(boosted), conditions.jumpBoost());

                for (int forward = sprint ? 1 : -1; forward < 2; forward++) {
                    for (int strafe = -1; strafe < 2; strafe++) {
                        final MovementInput input = new MovementInput(forward, strafe, sprint, boosted,
                                jumping, using, conditions.sneaking(), attack);
                        final MotionState state = MovementSimulator.tick(from, input, context);

                        if (!visitor.visit(state, input, index)) return;
                    }
                }
            }
        }
    }

    @FunctionalInterface
    private interface Visitor {
        boolean visit(MotionState state, MovementInput input, int math);
    }

    public record Result(MotionState state, MovementInput input, double error) {
    }
}
