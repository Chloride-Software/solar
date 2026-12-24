package top.solar.anticheat.movement.collision;

import java.util.List;

public interface CollisionWorld {
    List<Box> boxes(Box area);

    float slipperiness(double x, double y, double z);

    int soulSand(Box box);

    boolean isLoaded(double x, double z);
}
