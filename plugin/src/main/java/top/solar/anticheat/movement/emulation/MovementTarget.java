package top.solar.anticheat.movement.emulation;

public record MovementTarget(double x, double y, double z, boolean moving, boolean onGround) {
    private static final double MATCH = 1.0E-10D;
    private static final double UNREPORTED = 0.03D * 0.03D;
    private static final double GROUND_PENALTY = 1.0E-12D;

    public double error(final MotionState state) {
        final double y = state.y() - this.y;

        return this.horizontalError(state) + y * y + (state.onGround() == this.onGround ? 0.0D : GROUND_PENALTY);
    }

    public double horizontalError(final MotionState state) {
        final double x = state.x() - this.x;
        final double z = state.z() - this.z;

        return x * x + z * z;
    }

    public boolean matches(final double error) {
        return this.moving ? error < MATCH : error <= UNREPORTED;
    }
}
