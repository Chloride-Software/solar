package top.solar.anticheat.check.impl.movement;

import top.solar.anticheat.server.config.Settings;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.api.annotations.PartInfo;
import top.solar.anticheat.check.type.PositionCheck;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.player.exempt.ExemptType;
import top.solar.anticheat.movement.update.PositionUpdate;

/**
 * Check to detect vertical movement modifications indicative of flight cheats.
 */
@PartInfo(category = Category.MOVEMENT, name = "Gravity", description = "Detects for vertical movement modifications.")
public final class GravityPart extends Part implements PositionCheck {
    public GravityPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final PositionUpdate update) {
        final boolean velocity = data.getVelocityTracker().getTicksSinceVelocity() == 1;
        final boolean lastVelocity = data.getVelocityTracker().isLastTickVelocity();

        final boolean ground = data.getPositionTracker().isOnGround();
        final boolean lastGround = data.getPositionTracker().isLastOnGround();

        final double lastLastDeltaY = data.getPositionTracker().getLastLastDeltaY();
        final double deltaY = data.getPositionTracker().getDeltaY();

        double distance = Double.MAX_VALUE;
        double predicted = 0.0D;

        for (final boolean chunk : new boolean[]{false, true}) {
            double lastDeltaY = data.getPositionTracker().getLastDeltaY();

            if (!data.getPositionTracker().isLastPosition()) {
                lastDeltaY = (lastLastDeltaY - 0.08D) * 0.9800000190734863D;

                if (lastVelocity) lastDeltaY = data.getVelocityTracker().getLastVelocity().getY();
                if (Math.abs(lastDeltaY) < 0.005D) lastDeltaY = 0.0D;
            }

            double motionY = lastDeltaY - 0.08D;

            if (chunk) {
                if (data.getPositionTracker().getLastY() > 0.0D) {
                    motionY = -0.1D;
                } else {
                    motionY = 0.0D;
                }
            }

            motionY *= 0.9800000190734863D;

            if (velocity) motionY = data.getVelocityTracker().getVelocity().getY();
            if (Math.abs(motionY) < 0.005D) motionY = 0.0D;

            final double current = Math.abs(motionY - deltaY);

            if (current < distance) {
                predicted = motionY;
                distance = current;
            }
        }

        final double threshold = SolarMain.get(Settings.class).getMovementTolerance().getOffset()
                + (this.isExempt(ExemptType.SLOW) ? 0.03D : 0.0D);

        final boolean invalid = distance > threshold && !ground && !lastGround;
        final boolean exempt = this.isExempt(
                ExemptType.CLIMBABLE,
                ExemptType.PISTON,
                ExemptType.SLIME,
                ExemptType.VEHICLE,
                ExemptType.FLIGHT,
                ExemptType.TELEPORT,
                ExemptType.UNDER_BLOCK,
                ExemptType.WEB,
                ExemptType.LIQUID,
                ExemptType.TELEPORTED_RECENTLY
        );

        if (invalid && !exempt) {
            if (this.buffer.increase() > 1) {
                this.failNoAlert();
                this.notifyMitigation("Movement Validation");
            }
        } else {
            this.buffer.decreaseBy(0.01D);
        }
    }
}
