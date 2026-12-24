package top.solar.anticheat.user.tracker.impl;

import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.block.Block;
import top.solar.anticheat.movement.collision.Box;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.client.BlockDigEvent;
import top.solar.anticheat.network.packet.client.BlockPlaceEvent;
import top.solar.anticheat.network.packet.client.FlyingEvent;
import top.solar.anticheat.network.packet.server.BlockChangeEvent;
import top.solar.anticheat.network.packet.server.BlockSnapshot;
import top.solar.anticheat.network.packet.server.MultiBlockChangeEvent;
import top.solar.anticheat.network.packet.type.DigAction;
import top.solar.anticheat.network.packet.type.Face;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.user.tracker.Tracker;
import top.solar.anticheat.util.mcp.BlockPos;
import top.solar.anticheat.util.world.BlockUtil;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public final class PendingBlockTracker extends Tracker {
    private static final int ACTION_TICKS = 3;
    private static final int CONFIRMED_TICKS = 2;
    private static final double RANGE = 8.0D;
    private static final double REACH = 2.0D;

    private final Map<BlockPos, Pending> pending = new ConcurrentHashMap<>();
    private volatile int ticks;
    private int changes;

    public PendingBlockTracker(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof BlockPlaceEvent place) {
            this.handlePlace(place);
        } else if (event instanceof BlockDigEvent dig) {
            if (dig.getAction() == DigAction.START || dig.getAction() == DigAction.FINISH) {
                this.predict(new BlockPos(dig.getX(), dig.getY(), dig.getZ()));
            }
        } else if (event instanceof BlockChangeEvent change) {
            this.await(new BlockPos(change.getX(), change.getY(), change.getZ()));
        } else if (event instanceof MultiBlockChangeEvent change) {
            for (final BlockSnapshot block : change.getBlocks()) {
                this.await(new BlockPos(change.getChunkX() << 4 | block.x() & 15, block.y(),
                        change.getChunkZ() << 4 | block.z() & 15));
            }
        }
    }

    @Override
    public void handlePost(final AcPacketEvent event) {
        if (!(event instanceof FlyingEvent)) return;

        ++this.ticks;
        this.pending.values().removeIf(entry -> entry.expires <= this.ticks);
    }

    public Set<BlockPos> near(final Box box) {
        final Box area = new Box(box.minX() - REACH, box.minY() - REACH, box.minZ() - REACH,
                box.maxX() + REACH, box.maxY() + REACH, box.maxZ() + REACH);

        return this.pending.keySet().stream()
                .filter(position -> area.intersects(new Box(position.getX(), position.getY(), position.getZ(),
                        position.getX() + 1.0D, position.getY() + 1.0D, position.getZ() + 1.0D)))
                .collect(Collectors.toSet());
    }

    private void handlePlace(final BlockPlaceEvent place) {
        if (place.getFace() == Face.OTHER || !this.data.getPlayer().getItemInHand().getType().isSolid()) return;

        final BlockPos clicked = new BlockPos(place.getX(), place.getY(), place.getZ());
        final Block block = this.block(clicked);
        final boolean predicted = this.pending.containsKey(clicked);
        if (block == null || block.isEmpty() && !predicted) return;

        this.predict(block.getType().isSolid() || predicted ? this.beside(clicked, place.getFace()) : clicked);
    }

    private BlockPos beside(final BlockPos position, final Face face) {
        final int x = face == Face.EAST ? 1 : face == Face.WEST ? -1 : 0;
        final int y = face == Face.UP ? 1 : face == Face.DOWN ? -1 : 0;
        final int z = face == Face.SOUTH ? 1 : face == Face.NORTH ? -1 : 0;

        return new BlockPos(position.getX() + x, position.getY() + y, position.getZ() + z);
    }

    private Block block(final BlockPos position) {
        return BlockUtil.getBlockAsync(new Location(this.data.getPlayer().getWorld(),
                position.getX(), position.getY(), position.getZ()));
    }

    private void predict(final BlockPos position) {
        if (this.isNear(position)) this.pending.putIfAbsent(position, new Pending(this.ticks + ACTION_TICKS, 0));
    }

    private void await(final BlockPos position) {
        if (!this.isNear(position)) return;

        final Pending waiting = new Pending(Integer.MAX_VALUE, ++this.changes);
        this.pending.put(position, waiting);
        this.data.getConnectionTracker().confirm(() ->
                this.pending.replace(position, waiting, new Pending(this.ticks + CONFIRMED_TICKS, 0)));
    }

    private boolean isNear(final BlockPos position) {
        final PositionTracker tracker = this.data.getPositionTracker();

        return Math.abs(position.getX() - tracker.getX()) < RANGE && Math.abs(position.getY() - tracker.getY()) < RANGE
                && Math.abs(position.getZ() - tracker.getZ()) < RANGE;
    }

    private record Pending(int expires, int change) {
    }
}
