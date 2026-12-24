package top.solar.anticheat.check.impl.groundspoof;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.PartInfo;
import top.solar.anticheat.check.type.PositionCheck;
import top.solar.anticheat.movement.update.PositionUpdate;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.user.exempt.ExemptType;

@PartInfo(category = Category.GROUND_SPOOF, name = "Claim", description = "Checks for ground spoof.")
public final class ClaimPart extends Part implements PositionCheck {
    public ClaimPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final PositionUpdate update) {
        if (this.isExempt(ExemptType.CHUNK, ExemptType.CLIMBABLE,
                ExemptType.SLIME, ExemptType.BOAT)) return;


        final boolean ground = data.getPositionTracker().isOnGround();
        final boolean mathGround = data.getPositionTracker().getY() % 0.015625D == 0.0D;
        final boolean serverGround = data.getPositionTracker().isServerGround();

        if (ground && !mathGround && !serverGround) {
            if (this.buffer.increase() > 1) {
                this.failNoAlert("y: " + data.getPositionTracker().getY());
            }
        } else {
            this.buffer.decreaseBy(0.001D);
        }
    }
}
