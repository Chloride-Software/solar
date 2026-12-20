package top.solar.anticheat.check.impl.aim;

import top.solar.anticheat.check.Check;
import top.solar.anticheat.check.api.annotations.CheckManifest;
import top.solar.anticheat.check.type.RotationCheck;
import top.solar.anticheat.data.PlayerData;
import top.solar.anticheat.exempt.ExemptType;
import top.solar.anticheat.update.RotationUpdate;

@CheckManifest(name = "Aim", type = "A", description = "Detects rotations with rounding flaws.")
public final class AimA extends Check implements RotationCheck {
    public AimA(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final RotationUpdate update) {
        if (this.isExempt(ExemptType.AIM, ExemptType.TELEPORT)) return;

        final float constant = data.getRotationTracker().getSensitivity() / 142.0F;

        final float pitch = update.getPitch();
        final float yaw = update.getYaw();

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
