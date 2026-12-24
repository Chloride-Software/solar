package top.solar.anticheat.movement.emulation;

public record MovementConditions(float yaw, float walkSpeed, float sprintSpeed, int jumpBoost, boolean sneaking,
                                 boolean attacked, boolean boostedWalk, boolean unboostedSprint) {
    public float speed(final boolean boosted) {
        return boosted ? this.sprintSpeed : this.walkSpeed;
    }

    public boolean allowsGroundSpeed(final boolean sprint, final boolean boosted) {
        return sprint == boosted || (boosted ? this.boostedWalk : this.unboostedSprint);
    }
}
