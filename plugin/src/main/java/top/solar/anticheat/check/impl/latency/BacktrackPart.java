package top.solar.anticheat.check.impl.latency;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.PartInfo;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.client.UseEntityEvent;
import top.solar.anticheat.network.packet.type.UseAction;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.user.exempt.ExemptType;
import top.solar.anticheat.util.player.TrackerEntity;

@PartInfo(category = Category.LATENCY_ABUSE, name = "Backtrack", description = "Blocks hits on delayed entity positions.")
public final class BacktrackPart extends Part implements PacketCheck {
    private static final double REACH = 3.1D;

    public BacktrackPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (!(event instanceof UseEntityEvent use) || use.getAction() != UseAction.ATTACK
                || !this.data.getOverrides().detectAndPreventBacktrack()) return;

        final TrackerEntity target = this.data.getEntityTracker().getTrackerMap().get(use.getEntityId());

        if (target == null || target.getPendingSince() == 0L || this.isExempt(ExemptType.TELEPORTED_RECENTLY)) return;

        final long age = event.getTimestamp() - target.getPendingSince();

        if (age <= this.data.getConnectionTracker().getAverageLatency() + 100.0D || this.distance(target) <= REACH)
            return;

        event.cancel();
    }

    private double distance(final TrackerEntity target) {
        final double x = this.data.getPositionTracker().getX();
        final double y = this.data.getPositionTracker().getY() + 1.62D;
        final double z = this.data.getPositionTracker().getZ();

        final double deltaX = x - Math.max(target.getSentX() - 0.4D, Math.min(x, target.getSentX() + 0.4D));
        final double deltaY = y - Math.max(target.getSentY() - 0.1D, Math.min(y, target.getSentY() + 1.9D));
        final double deltaZ = z - Math.max(target.getSentZ() - 0.4D, Math.min(z, target.getSentZ() + 0.4D));

        return Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
    }
}
