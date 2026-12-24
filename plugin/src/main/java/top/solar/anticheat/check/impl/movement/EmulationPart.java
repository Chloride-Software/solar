package top.solar.anticheat.check.impl.movement;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.PartInfo;
import top.solar.anticheat.check.type.PositionCheck;
import top.solar.anticheat.movement.update.PositionUpdate;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.user.tracker.impl.EmulationTracker;
import top.solar.anticheat.user.tracker.impl.VelocityTracker;

@PartInfo(category = Category.MOVEMENT, name = "Emulation", description = "Compares movement with emulated vanilla physics.")
public final class EmulationPart extends Part implements PositionCheck {
    public EmulationPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final PositionUpdate update) {
        final EmulationTracker emulation = this.data.getEmulationTracker();

        if ((emulation.isHorizontalInvalid() || emulation.isVerticalInvalid()) && emulation.isReliable()) {
            final String debug = "h: " + Math.sqrt(emulation.getDistance()) + " v: " + emulation.getVerticalDistance();

            if (this.buffer.increase() > 2) {
                this.failNoAlert(debug);
            } else if (this.data.getVelocityTracker().getTicksSinceVelocity() > VelocityTracker.JUDGED_TICKS) {
                this.setback(debug);
            }
        } else {
            this.buffer.decreaseBy(0.25D);
        }
    }
}
