package top.solar.anticheat.update;

import lombok.AllArgsConstructor;

public record RotationUpdate(float yaw, float pitch, float lastYaw, float lastPitch, float deltaYaw, float deltaPitch,
                             float lastDeltaYaw, float lastDeltaPitch, float yawAccel, float pitchAccel,
                             double absGcdPitch, double absGcdYaw) {
}
