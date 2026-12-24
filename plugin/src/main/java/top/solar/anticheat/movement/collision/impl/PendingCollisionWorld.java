package top.solar.anticheat.movement.collision.impl;

import top.solar.anticheat.movement.collision.Box;
import top.solar.anticheat.movement.collision.CollisionWorld;
import top.solar.anticheat.util.mcp.BlockPos;
import top.solar.anticheat.util.mcp.MathHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public record PendingCollisionWorld(CollisionWorld delegate, Set<BlockPos> pending,
                                    boolean solid) implements CollisionWorld {
    @Override
    public List<Box> boxes(final Box area) {
        final List<Box> boxes = new ArrayList<>(this.delegate.boxes(area));
        boxes.removeIf(box -> this.isPending(box.minX(), box.minY(), box.minZ()));

        if (!this.solid) return boxes;

        for (final BlockPos position : this.pending) {
            final Box cube = new Box(position.getX(), position.getY(), position.getZ(),
                    position.getX() + 1.0D, position.getY() + 1.0D, position.getZ() + 1.0D);
            if (cube.intersects(area)) boxes.add(cube);
        }

        return boxes;
    }

    @Override
    public float slipperiness(final double x, final double y, final double z) {
        return this.isPending(x, y - 1.0D, z) ? 0.6F : this.delegate.slipperiness(x, y, z);
    }

    @Override
    public int soulSand(final Box box) {
        return this.delegate.soulSand(box);
    }

    @Override
    public boolean isLoaded(final double x, final double z) {
        return this.delegate.isLoaded(x, z);
    }

    private boolean isPending(final double x, final double y, final double z) {
        return this.pending.contains(new BlockPos(MathHelper.floor_double(x), MathHelper.floor_double(y),
                MathHelper.floor_double(z)));
    }
}
