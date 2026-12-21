package top.solar.anticheat.util.player;

import lombok.Data;

@Data
public final class Teleport {
    private final double x, y, z;
    private final boolean relativeX, relativeY, relativeZ;
    private final int teleportId;
}
