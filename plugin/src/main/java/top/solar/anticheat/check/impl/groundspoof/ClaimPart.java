package top.solar.anticheat.check.impl.groundspoof;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.PartInfo;
import top.solar.anticheat.check.type.PositionCheck;
import top.solar.anticheat.movement.update.PositionUpdate;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.user.exempt.ExemptType;
import top.solar.anticheat.user.tracker.impl.EmulationTracker;

@PartInfo(category = Category.GROUND_SPOOF, name = "Claim", description = "Checks for ground claims the emulator or world disagree with.")
public final class ClaimPart extends Part implements PositionCheck {
    public ClaimPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final PositionUpdate update) {
        if (this.isExempt(ExemptType.CHUNK, ExemptType.CLIMBABLE, ExemptType.SLIME, ExemptType.BOAT)) return;

        final EmulationTracker emulation = this.data.getEmulationTracker();
        final boolean precise = emulation.isReliable() && !emulation.isUncertain() && !emulation.isSettling();
        final boolean grounded = precise ? emulation.getPredicted().onGround()
                : this.data.getPositionTracker().isServerGround() || emulation.isNearPendingBlock();

        if (update.onGround() && !grounded) {
            if (this.buffer.increase() > 1) this.failNoAlert("y: " + update.y());
        } else {
            this.buffer.decreaseBy(0.01D);
        }
    }
}
