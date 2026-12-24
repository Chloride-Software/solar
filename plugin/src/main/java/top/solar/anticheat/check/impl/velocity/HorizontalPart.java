package top.solar.anticheat.check.impl.velocity;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.PartInfo;
import top.solar.anticheat.check.type.PositionCheck;
import top.solar.anticheat.movement.update.PositionUpdate;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.user.tracker.impl.EmulationTracker;
import top.solar.anticheat.user.tracker.impl.VelocityTracker;

@PartInfo(category = Category.VELOCITY, name = "Horizontal", description = "Compares horizontal knockback with the emulated result.")
public final class HorizontalPart extends Part implements PositionCheck {
    public HorizontalPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final PositionUpdate update) {
        if (this.data.getVelocityTracker().getTicksSinceVelocity() > VelocityTracker.JUDGED_TICKS) return;

        final EmulationTracker emulation = this.data.getEmulationTracker();

        if (emulation.isHorizontalInvalid() && emulation.isReliable()) {
            if (this.buffer.increase() > 1) this.fail("o: " + Math.sqrt(emulation.getDistance()));
        } else {
            this.buffer.decreaseBy(0.05D);
        }
    }
}
