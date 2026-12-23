package top.solar.anticheat.movement.emulation;

import java.util.List;

public interface CollisionWorld {
    List<Box> boxes(Box area);

    float slipperiness(double x, double y, double z);

    boolean isLoaded(double x, double z);
}
