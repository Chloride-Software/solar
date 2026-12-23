package top.solar.anticheat.check.impl.combat;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.api.annotations.PartInfo;
import top.solar.anticheat.check.type.RotationCheck;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.player.exempt.ExemptType;
import top.solar.anticheat.movement.update.RotationUpdate;

@PartInfo(category = Category.COMBAT_BEHAVIOR, name = "Rounding", description = "Detects rotations with rounding flaws.")
public final class RoundingPart extends Part implements RotationCheck {
    public RoundingPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final RotationUpdate update) {
        if (this.isExempt(ExemptType.AIM, ExemptType.TELEPORT)) return;

        final float constant = data.getRotationTracker().getSensitivity() / 142.0F;

        final float pitch = update.pitch();
        final float yaw = update.yaw();

        final float moduloPitch = Math.abs(pitch % constant);
        final float moduloYaw = Math.abs(yaw % constant);

        if (moduloPitch == 0.0D && moduloYaw == 0.0D) {
            if (this.buffer.increase() > 30) {
                this.fail("mP: " + moduloPitch);
            }
        } else {
            this.buffer.decreaseBy(0.05D);
        }
    }
}
