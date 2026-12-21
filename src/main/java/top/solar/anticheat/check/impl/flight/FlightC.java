package top.solar.anticheat.check.impl.flight;

import top.solar.anticheat.check.Check;
import top.solar.anticheat.check.api.annotations.CheckManifest;
import top.solar.anticheat.check.type.PositionCheck;
import top.solar.anticheat.data.PlayerData;
import top.solar.anticheat.exempt.ExemptType;
import top.solar.anticheat.update.PositionUpdate;
import top.solar.anticheat.core.event.type.EffectType;

@CheckManifest(name = "Flight", type = "C", description = "Checks for invalid step motion.")
public class FlightC extends Check implements PositionCheck {
    public FlightC(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final PositionUpdate update) {
        final boolean ground = update.isOnGround();

        final double modifierJump = data.getAttributeTracker().getPotionLevel(EffectType.JUMP_BOOST) * 0.1F;
        final double deltaY = update.getDeltaY() - modifierJump;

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
            this.fail("dY: %s", deltaY);
        }
    }
}
