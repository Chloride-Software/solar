package top.solar.anticheat.movement.emulation;

import top.solar.anticheat.movement.collision.Box;

public record MotionState(Box box, double motionX, double motionY, double motionZ, boolean onGround, int jumpTicks) {
    public double x() {
        return this.box.x();
    }

    public double y() {
        return this.box.minY();
    }

    public double z() {
        return this.box.z();
    }

    public MotionState withBox(final Box box) {
        return new MotionState(box, this.motionX, this.motionY, this.motionZ, this.onGround, this.jumpTicks);
    }

    public MotionState withGround(final boolean onGround) {
        return new MotionState(this.box, this.motionX, this.motionY, this.motionZ, onGround, this.jumpTicks);
    }

    public MotionState withMotion(final double x, final double y, final double z) {
        return new MotionState(this.box, x, y, z, this.onGround, this.jumpTicks);
    }
}
