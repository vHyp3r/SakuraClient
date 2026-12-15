package io.sakura.subseries.core.platform;

/** Snapshot of an entity sent by the game bridge. Read-only on purpose. */
public final class EntityRef {
    private final int id;
    private final String name;
    private final Vec3 position;
    private final Vec3 velocity;
    private final double health;
    private final boolean player;
    private final boolean alive;
    private final Object entity; // raw game entity, when the bridge carries it

    public EntityRef(int id, String name, Vec3 position, Vec3 velocity, double health, boolean player, boolean alive) {
        this(id, name, position, velocity, health, player, alive, null);
    }

    public EntityRef(int id, String name, Vec3 position, Vec3 velocity, double health, boolean player, boolean alive, Object entity) {
        this.id = id;
        this.name = name;
        this.position = position;
        this.velocity = velocity;
        this.health = health;
        this.player = player;
        this.alive = alive;
        this.entity = entity;
    }

    public int id() { return id; }
    public String name() { return name; }
    public Vec3 position() { return position; }
    public Vec3 velocity() { return velocity; }
    public double health() { return health; }
    public boolean player() { return player; }
    public boolean alive() { return alive; }
    public Object entity() { return entity; }

    /** Aim point: middle of the body. */
    public Vec3 center() {
        return position.add(0, 0.9, 0);
    }

    public double distanceTo(Vec3 from) {
        return position.distance(from);
    }
}
