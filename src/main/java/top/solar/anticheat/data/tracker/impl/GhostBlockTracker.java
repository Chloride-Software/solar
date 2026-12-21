package top.solar.anticheat.data.tracker.impl;

import top.solar.anticheat.core.event.AcPacketEvent;
import top.solar.anticheat.core.event.packet.client.BlockPlaceEvent;
import top.solar.anticheat.core.event.packet.client.FlyingEvent;
import top.solar.anticheat.data.PlayerData;
import top.solar.anticheat.data.tracker.Tracker;
import top.solar.anticheat.exempt.ExemptType;
import top.solar.anticheat.util.mcp.BlockPos;
import top.solar.anticheat.util.type.EvictingMap;

import java.util.Map;

/**
 * This is as basic as it gets this is just there to prevent any major bypass.
 */
public class GhostBlockTracker extends Tracker {
    private final Map<BlockPos, Long> blockMap = new EvictingMap<>(10);
    private double buffer;

    public GhostBlockTracker(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof FlyingEvent) {
            if (this.data.getExemptTracker().isExempt(ExemptType.CHUNK)) return;

            final boolean client = this.data.getPositionTracker().isOnGround();
            final boolean server = this.data.getPositionTracker().isServerGround();
            final boolean math = this.data.getPositionTracker().getY() % 0.015625D == 0.0D;

            handle:
            {
                if (!client || server || !math) break handle;

                boolean legit = false;

                for (final BlockPos position : this.blockMap.keySet()) {
                    final boolean x = Math.floor(this.data.getPositionTracker().getX()) == position.getX();
                    // TODO: 9/7/23 fix artemis packet api insaneness
                    final boolean y = true;
                    final boolean z = Math.floor(this.data.getPositionTracker().getZ()) == position.getZ();

                    legit |= x && y && z;
                }

                if (!legit) this.buffer++;
            }

            if (this.buffer > 2) {
                this.data.haram("Your blocks seems to be de-synced. Please rejoin.");
            }

            this.buffer = Math.max(this.buffer - 0.01D, 0.0D);
        } else if (event instanceof BlockPlaceEvent) {
            final BlockPlaceEvent place = ((BlockPlaceEvent) event);

            this.blockMap.put(new BlockPos(place.getX(), place.getY(), place.getZ()), event.getTimestamp());
        }
    }
}
