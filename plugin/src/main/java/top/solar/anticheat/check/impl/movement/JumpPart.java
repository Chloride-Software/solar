package top.solar.anticheat.check.impl.movement;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.PartInfo;
import top.solar.anticheat.check.type.PositionCheck;
import top.solar.anticheat.movement.update.PositionUpdate;
import top.solar.anticheat.network.packet.type.EffectType;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.user.exempt.ExemptType;

@PartInfo(category = Category.MOVEMENT, name = "Jump", description = "Detects invalid jump motion.")
public final class JumpPart extends Part implements PositionCheck {
    public JumpPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final PositionUpdate update) {
        final boolean onGround = update.onGround();
        final boolean lastOnGround = update.lastOnGround();

        final double deltaY = update.deltaY();

        final double modifierJump = data.getAttributeTracker().getPotionLevel(EffectType.JUMP_BOOST) * 0.1F;
        final double expectedJumpMotion = 0.42F + modifierJump;

        final double threshold = (this.isExempt(ExemptType.SLOW) ? 0.03D : 0.0D)
                + this.data.getOverrides().getMovement().getOffset();

        final boolean invalid = Math.abs(deltaY - expectedJumpMotion) > threshold && deltaY >= 0;
        final boolean exempt = this.isExempt(
                ExemptType.VEHICLE,
                ExemptType.CLIMBABLE,
                ExemptType.VELOCITY,
                ExemptType.PISTON,
                ExemptType.LIQUID,
                ExemptType.TELEPORT,
                ExemptType.WEB,
                ExemptType.BOAT,
                ExemptType.FLIGHT,
                ExemptType.SLIME,
                ExemptType.WALL,
                ExemptType.UNDER_BLOCK,
                ExemptType.CHUNK
        );

        if (!onGround && lastOnGround && invalid && !exempt) {
            this.failNoAlert("dY: " + deltaY);
        }
    }
}
