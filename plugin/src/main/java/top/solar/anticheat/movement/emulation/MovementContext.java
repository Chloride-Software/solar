package top.solar.anticheat.movement.emulation;

import top.solar.anticheat.movement.collision.CollisionWorld;
import top.solar.anticheat.util.math.client.ClientMath;

public record MovementContext(CollisionWorld world, ClientMath math, float yaw, float moveSpeed, int jumpBoost) {
}
