package top.solar.anticheat.util.player;

public record Teleport(double x, double y, double z, boolean relativeX, boolean relativeY, boolean relativeZ,
                       int teleportId) {
}
