package top.solar.anticheat.check.impl.movement;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.PartInfo;
import top.solar.anticheat.check.type.PositionCheck;
import top.solar.anticheat.movement.update.PositionUpdate;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.user.tracker.impl.EmulationTracker;

@PartInfo(category = Category.MOVEMENT, name = "Emulation", description = "Compares movement with emulated vanilla physics.")
public final class EmulationPart extends Part implements PositionCheck {
    private static final int VELOCITY_TICKS = 8;
    private static final double UNREPORTED = 0.03D;

    public EmulationPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final PositionUpdate update) {
        final EmulationTracker emulation = this.data.getEmulationTracker();
        final boolean uncertain = emulation.isUncertain();
        final double offset = this.data.getOverrides().getMovement().getOffset()
                + (uncertain || emulation.isSettling() ? UNREPORTED : 0.0D);

        final double horizontal = emulation.getDistance();
        final double vertical = emulation.getVerticalDistance();
        final double maxHorizontal = uncertain
                ? UNREPORTED * this.data.getPositionTracker().getDelayedFlyingTicks() : offset * offset;

        final boolean invalid = horizontal > maxHorizontal || vertical > offset;

        if (invalid && emulation.isReliable()) {
            final String debug = "h: " + Math.sqrt(horizontal) + " v: " + vertical;

            if (this.buffer.increase() > 2) {
                this.failNoAlert(debug);
            } else if (this.data.getVelocityTracker().getTicksSinceVelocity() > VELOCITY_TICKS) {
                this.setback(debug);
            }
        } else {
            this.buffer.decreaseBy(0.25D);
        }
    }
}
