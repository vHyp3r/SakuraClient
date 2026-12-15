package io.sakura.subseries.core.platform;

/** A camera rotation in Minecraft degrees. */
public record Rotation(float yaw, float pitch) {

    public Rotation wrapped() {
        return new Rotation(wrapDegrees(yaw), clamp(pitch, -90.0F, 90.0F));
    }

    /** Smallest signed difference from this yaw to {@code target}, in degrees. */
    public float yawDelta(float target) {
        return wrapDegrees(target - yaw);
    }

    /** Moves this rotation toward {@code target} by at most {@code step} degrees. */
    public Rotation stepTowards(Rotation target, float step) {
        float dy = yawDelta(target.yaw);
        float dp = target.pitch - pitch;
        float len = (float) Math.sqrt(dy * dy + dp * dp);
        if (len < 1.0E-4F || len <= step) {
            return target.wrapped();
        }
        float f = step / len;
        return new Rotation(yaw + dy * f, pitch + dp * f).wrapped();
    }

    public Vec3 direction() {
        double yawRad = Math.toRadians(yaw);
        double pitchRad = Math.toRadians(pitch);
        double cosPitch = Math.cos(pitchRad);
        return new Vec3(-Math.sin(yawRad) * cosPitch, -Math.sin(pitchRad), Math.cos(yawRad) * cosPitch);
    }

    /** Angle in degrees between the two look vectors. */
    public float angleTo(Rotation other) {
        Vec3 a = direction().normalize();
        Vec3 b = other.direction().normalize();
        double dot = a.x() * b.x() + a.y() * b.y() + a.z() * b.z();
        return (float) Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, dot))));
    }

    public static float wrapDegrees(float angle) {
        float a = angle % 360.0F;
        if (a >= 180.0F) {
            a -= 360.0F;
        }
        if (a < -180.0F) {
            a += 360.0F;
        }
        return a;
    }

    public static float clamp(float value, float min, float max) {
        return value < min ? min : Math.min(value, max);
    }
}
