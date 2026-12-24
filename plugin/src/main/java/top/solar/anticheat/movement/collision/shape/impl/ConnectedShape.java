package top.solar.anticheat.movement.collision.shape.impl;

import lombok.RequiredArgsConstructor;
import top.solar.anticheat.movement.collision.Box;
import top.solar.anticheat.movement.collision.shape.BlockShape;
import top.solar.anticheat.movement.collision.shape.BlockView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RequiredArgsConstructor
public final class ConnectedShape implements BlockShape {
    private static final int NORTH = 1, EAST = 2, SOUTH = 4, WEST = 8;

    private final Set<Integer> connects;
    private final Map<Integer, List<Box>> shapes = new HashMap<>();

    public void add(final int mask, final List<Box> boxes) {
        this.shapes.put(mask, boxes);
    }

    @Override
    public List<Box> resolve(final BlockView view, final int x, final int y, final int z) {
        int mask = 0;

        if (this.connects.contains(view.id(x, y, z - 1))) mask |= NORTH;
        if (this.connects.contains(view.id(x + 1, y, z))) mask |= EAST;
        if (this.connects.contains(view.id(x, y, z + 1))) mask |= SOUTH;
        if (this.connects.contains(view.id(x - 1, y, z))) mask |= WEST;

        return this.shapes.getOrDefault(mask, List.of());
    }
}
