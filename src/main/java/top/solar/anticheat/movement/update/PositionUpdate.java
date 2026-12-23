package top.solar.anticheat.movement.update;

import lombok.AllArgsConstructor;

public record PositionUpdate(double x, double y, double z, double lastX, double lastY, double lastZ, double deltaX,
                             double deltaY, double deltaZ, double lastDeltaX, double lastDeltaY, double lastDeltaZ,
                             boolean onGround, boolean lastOnGround, boolean position, boolean look) {
}
