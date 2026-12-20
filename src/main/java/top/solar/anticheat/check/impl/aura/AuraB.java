package top.solar.anticheat.check.impl.aura;

import top.solar.anticheat.check.Check;
import top.solar.anticheat.check.api.annotations.CheckManifest;
import top.solar.anticheat.check.type.PositionCheck;
import top.solar.anticheat.data.PlayerData;
import top.solar.anticheat.exempt.ExemptType;
import top.solar.anticheat.update.PositionUpdate;
import org.bukkit.entity.Player;

@CheckManifest(name = "Aura", type = "B", description = "Detects keep-sprint.")
public final class AuraB extends Check implements PositionCheck {
    public AuraB(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final PositionUpdate update) {
        if (data.getActionTracker().getAttackTimer().hasPassed(1)
                || !(data.getActionTracker().getTarget() instanceof Player)) return;

        final boolean exempt = this.isExempt(
                ExemptType.VEHICLE,
                ExemptType.CHUNK,
                ExemptType.FLIGHT,
                ExemptType.SLOW,
                ExemptType.PISTON,
                ExemptType.SLIME,
                ExemptType.LIQUID,
                ExemptType.TELEPORTED_RECENTLY
        );

        final boolean invalid = !data.getEmulationTracker().isHitSlowdown()
                && data.getEmulationTracker().isSprint()
                && data.getPositionTracker().isOnGround();

        if (invalid && !exempt) {
            if (this.buffer.increase() > 3) {
                this.fail();
            }
        } else {
            this.buffer.decreaseBy(0.1D);
        }
    }
}
