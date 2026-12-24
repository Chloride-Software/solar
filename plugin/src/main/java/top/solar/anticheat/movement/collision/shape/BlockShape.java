package top.solar.anticheat.movement.collision.shape;

import top.solar.anticheat.movement.collision.Box;

import java.util.List;

public interface BlockShape {
    List<Box> resolve(BlockView view, int x, int y, int z);
}
