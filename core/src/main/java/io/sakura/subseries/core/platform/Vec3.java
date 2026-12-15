package io.sakura.subseries.core.platform;

/** Immutable 3D point or vector. */
public record Vec3(double x, double y, double z) {
    public static final Vec3 ZERO = new Vec3(0, 0, 0);

    public Vec3 add(Vec3 o) {
        return new Vec3(x + o.x, y + o.y, z + o.z);
    }

    public Vec3 add(double dx, double dy, double dz) {
        return new Vec3(x + dx, y + dy, z + dz);
    }

    public Vec3 sub(Vec3 o) {
        return new Vec3(x - o.x, y - o.y, z - o.z);
    }

    public Vec3 mul(double f) {
        return new Vec3(x * f, y * f, z * f);
    }

    public double length() {
        return Math.sqrt(x * x + y * y + z * z);
    }

    public double distance(Vec3 o) {
        return sub(o).length();
    }

    public double horizontalDistance(Vec3 o) {
        double dx = x - o.x;
        double dz = z - o.z;
        return Math.sqrt(dx * dx + dz * dz);
    }

    public Vec3 normalize() {
        double len = length();
        return len < 1.0E-6 ? ZERO : mul(1.0 / len);
    }

    /** Yaw in degrees that looks from this point to {@code o}, Minecraft convention. */
    public float yawTo(Vec3 o) {
        return (float) Math.toDegrees(Math.atan2(o.z - z, o.x - x)) - 90.0F;
    }

    /** Pitch in degrees that looks from this point to {@code o}. */
    public float pitchTo(Vec3 o) {
        double dx = o.x - x;
        double dy = o.y - y;
        double dz = o.z - z;
        double flat = Math.sqrt(dx * dx + dz * dz);
        return (float) -Math.toDegrees(Math.atan2(dy, flat));
    }

    @Override
    public String toString() {
        return String.format("(%.2f, %.2f, %.2f)", x, y, z);
    }
}
