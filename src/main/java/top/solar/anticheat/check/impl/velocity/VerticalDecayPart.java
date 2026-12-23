package top.solar.anticheat.check.impl.velocity;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.api.annotations.PartInfo;
import top.solar.anticheat.check.type.PositionCheck;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.player.exempt.ExemptType;
import top.solar.anticheat.movement.update.PositionUpdate;

@PartInfo(category = Category.VELOCITY, name = "VerticalDecay", description = "Checks for vertical velocity modifications.")
public final class VerticalDecayPart extends Part implements PositionCheck {
    private double velocity;

    public VerticalDecayPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final PositionUpdate update) {
        if (data.getVelocityTracker().getTicksSinceVelocity() > 3) return;

        if (data.getVelocityTracker().getTicksSinceVelocity() == 1) {
            this.velocity = data.getVelocityTracker().getVelocity().getY();
        }

        final double deltaY = data.getPositionTracker().getDeltaY();
        final double percentage = deltaY / this.velocity;

        final boolean exempt = this.isExempt(
                ExemptType.JOIN,
                ExemptType.TELEPORTED_RECENTLY,
                ExemptType.PISTON,
                ExemptType.FLIGHT,
                ExemptType.LIQUID,
                ExemptType.SLIME,
                ExemptType.VEHICLE,
                ExemptType.CHUNK,
                ExemptType.CLIMBABLE,
                ExemptType.SOUL_SAND,
                ExemptType.WEB,
                ExemptType.ICE,
                ExemptType.UNDER_BLOCK,
                ExemptType.STEP
        ) || update.onGround();

        if (percentage < 0.99 && this.velocity > 0 && !exempt) {
            if (this.buffer.increase() > 7) {
                this.fail("p: %s", (percentage * 100));
            }
        } else {
            this.buffer.decreaseBy(0.125);
        }

        this.velocity -= 0.08D;
        this.velocity *= 0.9800000190734863D;

        if (Math.abs(this.velocity) < 0.005D) this.velocity = 0.0;
    }
}