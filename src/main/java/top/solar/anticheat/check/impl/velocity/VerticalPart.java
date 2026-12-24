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
import top.solar.anticheat.network.event.type.EffectType;

@PartInfo(category = Category.VELOCITY, name = "Vertical", description = "Checks for vertical velocity modifications.")
public final class VerticalPart extends Part implements PositionCheck {
    public VerticalPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final PositionUpdate update) {
        if (data.getVelocityTracker().getTicksSinceVelocity() != 1) return;

        final float expectedJumpMotion = 0.42F + (data.getAttributeTracker().getPotionLevel(EffectType.JUMP_BOOST) * 0.1F);

        final double deltaY = data.getPositionTracker().getDeltaY();
        final double velocityY = data.getVelocityTracker().getVelocity().getY();

        final double offset = Math.abs(deltaY - velocityY);
        final double jumpOffset = Math.abs(deltaY - expectedJumpMotion);

        final double compensation = 0.03D * data.getPositionTracker().getDelayedFlyingTicks();
        final double max = (this.isExempt(ExemptType.SLOW) ? compensation : SolarMain.get(Settings.class).getMovementTolerance().getOffset());

        final boolean primary = offset > max && jumpOffset > 1.0E-08;
        final boolean secondary = offset > max && jumpOffset > max && data.getEmulationTracker().isJump();

        final boolean invalid = (primary || secondary) && velocityY > 0.05;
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
        );

        if (invalid && !exempt) {
            if (this.buffer.increase() > 1) {
                this.fail();
            }
        } else {
            this.buffer.decreaseBy(0.1D);
        }
    }
}