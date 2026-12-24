package top.solar.anticheat.check.impl.movement;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.api.annotations.PartInfo;
import top.solar.anticheat.check.type.PositionCheck;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.player.exempt.ExemptType;
import top.solar.anticheat.movement.update.PositionUpdate;
import top.solar.anticheat.network.event.type.EffectType;

@PartInfo(category = Category.MOVEMENT, name = "Step", description = "Checks for invalid step motion.")
public class StepPart extends Part implements PositionCheck {
    public StepPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final PositionUpdate update) {
        final boolean ground = update.onGround();

        final double modifierJump = data.getAttributeTracker().getPotionLevel(EffectType.JUMP_BOOST) * 0.1F;
        final double deltaY = update.deltaY() - modifierJump;

        final boolean exempt = this.isExempt(
                ExemptType.VEHICLE,
                ExemptType.VELOCITY,
                ExemptType.PISTON,
                ExemptType.TELEPORT,
                ExemptType.BOAT,
                ExemptType.FLIGHT,
                ExemptType.SLIME,
                ExemptType.CHUNK
        );

        if (deltaY > 0.6f && ground && !exempt) {
            this.failNoAlert();
            this.notifyMitigation("Movement Validation");
        }
    }
}
