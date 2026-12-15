package io.sakura.subseries.platform.java;

import io.sakura.subseries.core.Target;
import io.sakura.subseries.core.platform.EntityRef;
import io.sakura.subseries.core.platform.Rotation;
import io.sakura.subseries.core.platform.UnimplementedBridge;
import io.sakura.subseries.core.platform.Vec3;

import java.util.List;
import java.util.Optional;

/**
 * Bridge for Java Edition. This file is the one place that talks to Minecraft.
 *
 * <p>Everything below has to be filled in from the game client. The hooks that the Fabric mixins
 * should call are named in the comments. Until a method is wired, it throws with its own name, so
 * a half finished port does not silently do nothing.</p>
 */
public final class JavaBridge extends UnimplementedBridge {
    private final Object player;
    private final Object world;

    /**
     * @param player the local {@code ClientPlayerEntity}
     * @param world  the local {@code ClientWorld}
     */
    public JavaBridge(Object player, Object world) {
        this.player = player;
        this.world = world;
    }

    public Object player() {
        return player;
    }

    public Object world() {
        return world;
    }

    @Override
    public Target target() {
        return Target.JAVA;
    }

    @Override
    public String platformName() {
        return "Java 1.21";
    }

    // ---- player ----

    @Override
    public Vec3 position() {
        // ClientPlayerEntity#getPos()
        throw todo("position");
    }

    @Override
    public Rotation rotation() {
        // ClientPlayerEntity#getYaw() and #getPitch()
        throw todo("rotation");
    }

    @Override
    public void setRotation(Rotation rotation, boolean silent) {
        // silent: send PlayerMoveC2SPacket.LookAndOnGround with the new angles and leave
        // player.setYaw / setPitch alone. Client: set both so the screen turns too.
        throw todo("setRotation");
    }

    @Override
    public void setReach(double blocks) {
        // Set the entity interaction range used in MinecraftClient#doAttack.
        throw todo("setReach");
    }

    @Override
    public boolean hasSupport(double forwardOffset, double sideOffset) {
        // Sample the block state under (position + forward offset + side offset) shifted by -0.05 on Y.
        throw todo("hasSupport");
    }

    // ---- world ----

    @Override
    public List<EntityRef> entities(double radius) {
        // ClientWorld#getEntities() filtered by distance, mapped to EntityRef.
        throw todo("entities");
    }

    @Override
    public Optional<EntityRef> crosshair(double maxDistance) {
        // MinecraftClient#crosshairTarget of type EntityHitResult.
        throw todo("crosshair");
    }

    // ---- inventory ----

    @Override
    public int findSlot(String itemId) {
        // PlayerInventory#getStack(i).getItem() registry id compared to itemId.
        throw todo("findSlot");
    }

    @Override
    public boolean swapOffhand(String itemId) {
        // ClickSlotC2SPacket with the swap action (button 40) for the found slot.
        throw todo("swapOffhand");
    }

    // ---- actions ----

    @Override
    public void attack(EntityRef target) {
        // MinecraftClient#doAttack() with the entity looked up by id.
        throw todo("attack");
    }

    @Override
    public void sendPacket(String channel, String payload) {
        // CustomPayloadC2SPacket with an Identifier of channel and a string payload.
        throw todo("sendPacket");
    }

    @Override
    public void setTimerMultiplier(double multiplier) {
        // Scale the tick delta in MinecraftClient#tick.
        throw todo("setTimerMultiplier");
    }
}
