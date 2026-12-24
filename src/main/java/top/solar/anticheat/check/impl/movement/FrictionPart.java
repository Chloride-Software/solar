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
 * Check to detect horizontal movement modifications.
 */
@PartInfo(category = Category.MOVEMENT, name = "Friction", description = "Checks for horizontal movement modifications.")
public final class FrictionPart extends Part implements PositionCheck {
    public FrictionPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final PositionUpdate update) {
        if (!update.position()) return;

        final double smallest = data.getEmulationTracker().getDistance();
        final double compensation = 0.03D * data.getPositionTracker().getDelayedFlyingTicks();

        final double offset = SolarMain.get(Settings.class).getMovementTolerance().getOffset();
        final double max = data.getExemptTracker().isExempt(ExemptType.SLOW) ? compensation : offset * offset;

        final boolean invalid = smallest > max;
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
                ExemptType.WALL,
                ExemptType.STEP,
                ExemptType.SNEAK_EDGE
        );

        if (invalid && !exempt) {
            if (this.buffer.increase() > 2) {
                this.failNoAlert();
                this.notifyMitigation("Movement Validation");
            }
        } else {
            this.buffer.decreaseBy(0.25D);
        }
    }
}
