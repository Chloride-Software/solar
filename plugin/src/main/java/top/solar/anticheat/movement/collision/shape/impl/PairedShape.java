package top.solar.anticheat.movement.collision.shape.impl;

import top.solar.anticheat.movement.collision.Box;
import top.solar.anticheat.movement.collision.shape.BlockShape;
import top.solar.anticheat.movement.collision.shape.BlockView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class PairedShape implements BlockShape {
    private static final int UPPER = 8;

    private final Map<Integer, List<Box>> shapes = new HashMap<>();

    public void add(final int data, final int pair, final List<Box> boxes) {
        this.shapes.put(this.key(data, pair), boxes);
    }

    @Override
    public List<Box> resolve(final BlockView view, final int x, final int y, final int z) {
        final int data = view.data(x, y, z);
        final int other = (data & UPPER) == 0 ? y + 1 : y - 1;

        return this.shapes.getOrDefault(this.key(data, view.data(x, other, z)), List.of());
    }

    private int key(final int data, final int pair) {
        return data << 4 | pair;
    }
}
