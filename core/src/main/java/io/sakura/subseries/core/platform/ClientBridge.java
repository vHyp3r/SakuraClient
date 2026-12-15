package io.sakura.subseries.core.platform;

import io.sakura.subseries.core.Target;

import java.util.List;
import java.util.Optional;

/**
 * Everything a module may do to the game. The Java and Bedrock platform projects implement
 * this interface. Modules never touch game classes directly, so the same module logic is
 * testable without a running game.
 */
public interface ClientBridge {

    Target target();

    String platformName();

    // ---- player ----

    Vec3 position();

    default Vec3 eyePosition() {
        return position().add(0, 1.62, 0);
    }

    Rotation rotation();

    /**
     * Writes a rotation.
     *
     * @param silent true keeps the player's own screen still and only sends the rotation to
     *               the server. That is what the Ghost and Silent features use.
     */
    void setRotation(Rotation rotation, boolean silent);

    boolean onGround();

    boolean sneaking();

    void setSneaking(boolean value);

    boolean sprinting();

    void setSprinting(boolean value);

    /** True when a movement key is held. */
    boolean moving();

    double reach();

    void setReach(double blocks);

    /** Player health in half hearts, like the vanilla health bar. */
    double health();

    /** Leaves the server. */
    void disconnect();

    // ---- world ----

    List<EntityRef> entities(double radius);

    Optional<EntityRef> crosshair(double maxDistance);

    /** True when the block under the player's feet plus the offsets is solid. SafeWalk and FastBridge use this. */
    boolean hasSupport(double forwardOffset, double sideOffset);

    boolean lineOfSight(Vec3 from, EntityRef target);

    String dimension();

    // ---- inventory ----

    /** Hotbar slot 0..8. */
    int selectedSlot();

    void selectSlot(int slot);

    int count(String itemId);

    /** First hotbar slot holding the item, or -1. */
    int findSlot(String itemId);

    /** Uses or swaps the item in a hotbar slot. */
    boolean useSlot(int slot, boolean toOffhand);

    boolean swapOffhand(String itemId);

    // ---- actions ----

    void swing();

    void attack(EntityRef target);

    void useItem();

    /** Jumps, the same as pressing the jump key. */
    void jump();

    void placeBlock(int x, int y, int z, int face);

    void breakBlock(int x, int y, int z);

    void sendChat(String message);

    /** Sends a plugin channel payload. Bedrock uses this for CPE style anarchy features. */
    void sendPacket(String channel, String payload);

    // ---- timing and display ----

    void setTimerMultiplier(double multiplier);

    /** Current frames per second, for HUD modules. */
    int fps();

    /** Round trip time to the server in milliseconds. */
    int ping();

    /** Durability left on the four armour pieces, head to feet. -1 for an empty slot. */
    List<Integer> armorDurability();

    /** Status effects on the player right now. */
    List<Effect> effects();

    /** Field of view multiplier. 1.0 is normal, below 1.0 is zoom. */
    void setZoom(double multiplier);

    void notify(String message);

    HudRenderer hud();
}
