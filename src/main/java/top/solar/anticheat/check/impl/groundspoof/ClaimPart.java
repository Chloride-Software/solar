package top.solar.anticheat.check.impl.groundspoof;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.api.annotations.PartInfo;
import top.solar.anticheat.check.type.PositionCheck;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.player.exempt.ExemptType;
import top.solar.anticheat.movement.update.PositionUpdate;

@PartInfo(category = Category.GROUND_SPOOF, name = "Claim", description = "Checks for ground spoof.")
public final class ClaimPart extends Part implements PositionCheck {
    public ClaimPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final PositionUpdate update) {
        if (this.isExempt(ExemptType.CHUNK, ExemptType.CLIMBABLE,
                ExemptType.SLIME, ExemptType.BOAT)) return;

        // todo: make sure it doesnt false because of 0.03 now since it doesn't exempt anymore

        final boolean ground = data.getPositionTracker().isOnGround();
        final boolean mathGround = data.getPositionTracker().getY() % 0.015625D == 0.0D;
        final boolean serverGround = data.getPositionTracker().isServerGround();

        if (ground && !mathGround && !serverGround) {
            if (this.buffer.increase() > 1) {
                this.failNoAlert();
                this.notifyMitigation("Ground Spoof");
            }
        } else {
            this.buffer.decreaseBy(0.001D);
        }
    }
}