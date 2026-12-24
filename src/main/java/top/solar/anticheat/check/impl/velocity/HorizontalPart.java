package top.solar.anticheat.check.impl.velocity;

import top.solar.anticheat.server.config.Settings;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.api.annotations.PartInfo;
import top.solar.anticheat.check.type.PositionCheck;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.player.exempt.ExemptType;
import top.solar.anticheat.movement.update.PositionUpdate;

@PartInfo(category = Category.VELOCITY, name = "Horizontal", description = "Detects for any horizontal velocity modification.")
public final class HorizontalPart extends Part implements PositionCheck {
    public HorizontalPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final PositionUpdate update) {
        if (data.getVelocityTracker().getTicksSinceVelocity() > 8) return;

        final double distance = data.getEmulationTracker().getDistance();
        final double compensation = 0.03D * data.getPositionTracker().getDelayedFlyingTicks();

        final double offset = SolarMain.get(Settings.class).getMovementTolerance().getOffset();
        final boolean invalid = distance > (this.isExempt(ExemptType.SLOW) ? compensation : offset * offset);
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
                ExemptType.SLOW,
                ExemptType.WALL,
                ExemptType.STEP,
                ExemptType.GHOST_WALL
        );

        if (invalid && !exempt) {
            if (this.buffer.increase() > 1) {
                this.fail("o: " + distance);
            }
        } else {
            this.buffer.decreaseBy(0.05D);
        }
    }
}