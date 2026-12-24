package top.solar.anticheat.movement.collision.shape.impl;

import lombok.RequiredArgsConstructor;
import top.solar.anticheat.movement.collision.Box;
import top.solar.anticheat.movement.collision.shape.BlockShape;
import top.solar.anticheat.movement.collision.shape.BlockView;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@RequiredArgsConstructor
public final class StairShape implements BlockShape {
    private static final int TOP = 4;

    private final Set<Integer> stairs;

    @Override
    public List<Box> resolve(final BlockView view, final int x, final int y, final int z) {
        final int data = view.data(x, y, z) & 7;
        final Direction facing = Direction.of(data);
        final Direction outer = this.corner(view, x, y, z, data, facing);
        final Direction inner = outer == null ? this.corner(view, x, y, z, data, facing.opposite()) : null;

        final double base = (data & TOP) != 0 ? 0.5D : 0.0D;
        final double step = 0.5D - base;
        final List<Box> boxes = new ArrayList<>(3);

        boxes.add(new Box(0.0D, base, 0.0D, 1.0D, base + 0.5D, 1.0D));
        boxes.add(outer == null ? this.half(facing, step) : this.quarter(facing, outer, step));
        if (inner != null) boxes.add(this.quarter(facing.opposite(), inner, step));

        return boxes;
    }

    private Direction corner(final BlockView view, final int x, final int y, final int z, final int data, final Direction side) {
        final int neighbour = this.stair(view, x + side.x, y, z + side.z);
        if (neighbour < 0 || (neighbour & TOP) != (data & TOP)) return null;

        final Direction turn = Direction.of(neighbour);
        if (turn == side || turn == side.opposite()) return null;

        final Direction blocker = side == Direction.of(data) ? turn.opposite() : turn;

        return this.stair(view, x + blocker.x, y, z + blocker.z) == data ? null : turn;
    }

    private int stair(final BlockView view, final int x, final int y, final int z) {
        return this.stairs.contains(view.id(x, y, z)) ? view.data(x, y, z) & 7 : -1;
    }

    private Box half(final Direction side, final double bottom) {
        return new Box(Math.max(side.x, 0) * 0.5D, bottom, Math.max(side.z, 0) * 0.5D,
                side.x < 0 ? 0.5D : 1.0D, bottom + 0.5D, side.z < 0 ? 0.5D : 1.0D);
    }

    private Box quarter(final Direction first, final Direction second, final double bottom) {
        final int x = first.x + second.x, z = first.z + second.z;

        return new Box(Math.max(x, 0) * 0.5D, bottom, Math.max(z, 0) * 0.5D,
                x < 0 ? 0.5D : 1.0D, bottom + 0.5D, z < 0 ? 0.5D : 1.0D);
    }

    @RequiredArgsConstructor
    private enum Direction {
        EAST(1, 0),
        WEST(-1, 0),
        SOUTH(0, 1),
        NORTH(0, -1);

        private static final Direction[] VALUES = values();

        private final int x, z;

        static Direction of(final int data) {
            return VALUES[data & 3];
        }

        Direction opposite() {
            return VALUES[this.ordinal() ^ 1];
        }
    }
}
