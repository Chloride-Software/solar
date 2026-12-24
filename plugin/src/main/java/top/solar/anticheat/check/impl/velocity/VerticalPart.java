package top.solar.anticheat.check.impl.velocity;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.PartInfo;
import top.solar.anticheat.check.type.PositionCheck;
import top.solar.anticheat.movement.update.PositionUpdate;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.user.tracker.impl.EmulationTracker;
import top.solar.anticheat.user.tracker.impl.VelocityTracker;

@PartInfo(category = Category.VELOCITY, name = "Vertical", description = "Compares vertical knockback with the emulated result.")
public final class VerticalPart extends Part implements PositionCheck {
    public VerticalPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final PositionUpdate update) {
        if (this.data.getVelocityTracker().getTicksSinceVelocity() > VelocityTracker.JUDGED_TICKS) return;

        final EmulationTracker emulation = this.data.getEmulationTracker();

        if (emulation.isVerticalInvalid() && emulation.isReliable()) {
            if (this.buffer.increase() > 1) this.fail("o: " + emulation.getVerticalDistance());
        } else {
            this.buffer.decreaseBy(0.1D);
        }
    }
}
