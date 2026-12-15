package io.sakura.subseries.core.platform;

/** Snapshot of an entity sent by the game bridge. Read-only on purpose. */
public record EntityRef(
        int id,
        String name,
        Vec3 position,
        Vec3 velocity,
        double health,
        boolean player,
        boolean alive) {

    /** Aim point: middle of the body. */
    public Vec3 center() {
        return position.add(0, 0.9, 0);
    }

    public double distanceTo(Vec3 from) {
        return position.distance(from);
    }
}
