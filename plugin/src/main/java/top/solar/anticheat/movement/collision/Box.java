package top.solar.anticheat.movement.collision;

public record Box(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
    private static final double HALF_WIDTH = 0.6F / 2.0F;
    private static final double HEIGHT = 1.8F;

    public static Box of(final double x, final double y, final double z) {
        return new Box(x - HALF_WIDTH, y, z - HALF_WIDTH, x + HALF_WIDTH, y + HEIGHT, z + HALF_WIDTH);
    }

    public double x() {
        return (this.minX + this.maxX) / 2.0D;
    }

    public double z() {
        return (this.minZ + this.maxZ) / 2.0D;
    }

    public Box offset(final double x, final double y, final double z) {
        return new Box(this.minX + x, this.minY + y, this.minZ + z, this.maxX + x, this.maxY + y, this.maxZ + z);
    }

    public Box shrink(final double amount) {
        return new Box(this.minX + amount, this.minY + amount, this.minZ + amount,
                this.maxX - amount, this.maxY - amount, this.maxZ - amount);
    }

    public Box extend(final double x, final double y, final double z) {
        return new Box(this.minX + Math.min(x, 0.0D), this.minY + Math.min(y, 0.0D), this.minZ + Math.min(z, 0.0D),
                this.maxX + Math.max(x, 0.0D), this.maxY + Math.max(y, 0.0D), this.maxZ + Math.max(z, 0.0D));
    }

    public boolean intersects(final Box other) {
        return other.maxX > this.minX && other.minX < this.maxX
                && other.maxY > this.minY && other.minY < this.maxY
                && other.maxZ > this.minZ && other.minZ < this.maxZ;
    }

    public double clipX(final Box mover, double offset) {
        if (mover.maxY <= this.minY || mover.minY >= this.maxY || mover.maxZ <= this.minZ || mover.minZ >= this.maxZ) {
            return offset;
        }

        if (offset > 0.0D && mover.maxX <= this.minX) offset = Math.min(offset, this.minX - mover.maxX);
        if (offset < 0.0D && mover.minX >= this.maxX) offset = Math.max(offset, this.maxX - mover.minX);

        return offset;
    }

    public double clipY(final Box mover, double offset) {
        if (mover.maxX <= this.minX || mover.minX >= this.maxX || mover.maxZ <= this.minZ || mover.minZ >= this.maxZ) {
            return offset;
        }

        if (offset > 0.0D && mover.maxY <= this.minY) offset = Math.min(offset, this.minY - mover.maxY);
        if (offset < 0.0D && mover.minY >= this.maxY) offset = Math.max(offset, this.maxY - mover.minY);

        return offset;
    }

    public double clipZ(final Box mover, double offset) {
        if (mover.maxX <= this.minX || mover.minX >= this.maxX || mover.maxY <= this.minY || mover.minY >= this.maxY) {
            return offset;
        }

        if (offset > 0.0D && mover.maxZ <= this.minZ) offset = Math.min(offset, this.minZ - mover.maxZ);
        if (offset < 0.0D && mover.minZ >= this.maxZ) offset = Math.max(offset, this.maxZ - mover.minZ);

        return offset;
    }
}
