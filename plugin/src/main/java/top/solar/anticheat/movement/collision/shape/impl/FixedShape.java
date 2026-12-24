package top.solar.anticheat.movement.collision.shape.impl;

import top.solar.anticheat.movement.collision.Box;
import top.solar.anticheat.movement.collision.shape.BlockShape;
import top.solar.anticheat.movement.collision.shape.BlockView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FixedShape implements BlockShape {
    private final Map<Integer, List<Box>> shapes = new HashMap<>();

    public void add(final int data, final List<Box> boxes) {
        this.shapes.put(data, boxes);
    }

    @Override
    public List<Box> resolve(final BlockView view, final int x, final int y, final int z) {
        return this.shapes.getOrDefault(view.data(x, y, z), List.of());
    }
}
