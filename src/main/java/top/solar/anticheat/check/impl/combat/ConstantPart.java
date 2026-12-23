package top.solar.anticheat.check.impl.combat;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.api.annotations.PartInfo;
import top.solar.anticheat.check.type.RotationCheck;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.player.exempt.ExemptType;
import top.solar.anticheat.movement.update.RotationUpdate;

/**
 * Check to detect rotations without a rotation constant.
 */
@PartInfo(category = Category.COMBAT_BEHAVIOR, name = "Constant", description = "Detects rotations without a constant.")
public final class ConstantPart extends Part implements RotationCheck {
    public ConstantPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final RotationUpdate update) {
        if (this.isExempt(ExemptType.AIM)) return;

        final float deltaYaw = update.deltaYaw();
        final float deltaPitch = update.deltaPitch();

        if (deltaYaw < 1.0F || deltaPitch < 1.0F) return;

        final float divisorX = data.getRotationTracker().getDivisorX();
        final float divisorY = data.getRotationTracker().getDivisorY();

        final float divisorMax = Math.max(divisorX, divisorY);

        if (divisorMax < 0.0078125F) {
            if (this.buffer.increaseBy(0.3D) > 8) {
                this.fail("dM: " + divisorMax);
            }
        } else {
            this.buffer.decreaseBy(0.1D);
        }
    }
}
