package top.solar.anticheat.check.impl.movement;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.api.annotations.PartInfo;
import top.solar.anticheat.check.api.enums.CheckState;
import top.solar.anticheat.check.type.PositionCheck;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.player.exempt.ExemptType;
import top.solar.anticheat.movement.update.PositionUpdate;

@PartInfo(category = Category.MOVEMENT, name = "Fall", description = "Checks for invalid fall motion.", state = CheckState.EXPERIMENTAL)
public class FallPart extends Part implements PositionCheck {
    public FallPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final PositionUpdate update) {
        final double deltaY = update.deltaY();
        final double lastDeltaY = update.lastDeltaY();

        final boolean ground = update.onGround();
        final boolean lastOnGround = update.lastOnGround();

        final boolean startedFalling = deltaY <= 0.2 && !ground;

        final boolean invalid = !ground && !lastOnGround && deltaY >= lastDeltaY && startedFalling;
        final boolean exempt = this.isExempt(
                ExemptType.VEHICLE,
                ExemptType.VELOCITY,
                ExemptType.PISTON,
                ExemptType.CLIMBABLE,
                ExemptType.TELEPORT,
                ExemptType.BOAT,
                ExemptType.TELEPORTED_RECENTLY,
                ExemptType.UNDER_BLOCK,
                ExemptType.WEB,
                ExemptType.FLIGHT,
                ExemptType.SLIME,
                ExemptType.CHUNK,
                ExemptType.LIQUID,
                ExemptType.JOIN
        );

        if (invalid && !exempt) {
            if (this.buffer.increase() > 2) {
                this.failNoAlert();
                this.notifyMitigation("Movement Validation");
            }
        } else {
            this.buffer.decreaseBy(0.125f);
        }
    }
}
