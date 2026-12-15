package io.sakura.subseries.platform.bedrock;

import io.sakura.subseries.core.Target;
import io.sakura.subseries.core.platform.EntityRef;
import io.sakura.subseries.core.platform.Rotation;
import io.sakura.subseries.core.platform.UnimplementedBridge;

import java.util.List;

/**
 * Bridge for Bedrock Edition.
 *
 * <p>Bedrock has no Java bytecode to hook into from a mod loader, so a host has to carry this
 * class: a native injector that calls into the Java side, or a proxy that parses RakNet frames.
 * The methods match the Java bridge one to one, which keeps the module logic identical between
 * the two platforms.</p>
 */
public final class BedrockBridge extends UnimplementedBridge {
    private final BedrockSession session;

    public BedrockBridge(BedrockSession session) {
        this.session = session;
    }

    public BedrockSession session() {
        return session;
    }

    @Override
    public Target target() {
        return Target.BEDROCK;
    }

    @Override
    public String platformName() {
        return "Bedrock 1.21.50";
    }

    @Override
    public void setRotation(Rotation rotation, boolean silent) {
        // Bedrock: write PlayerAuthInput (move vector + look) with the new angles. Silent means the
        // host keeps the camera on the player's own angles and only the auth input changes.
        throw todo("setRotation");
    }

    @Override
    public void placeBlock(int x, int y, int z, int face) {
        // InventoryTransaction packet, UseItemOn action, with the block position and face.
        throw todo("placeBlock");
    }

    @Override
    public void breakBlock(int x, int y, int z) {
        // PlayerAction packet, START_BREAK / STOP_BREAK with the block position.
        throw todo("breakBlock");
    }

    @Override
    public List<EntityRef> entities(double radius) {
        // Read the entity list the host keeps from AddEntity / SetActorData packets.
        throw todo("entities");
    }

    @Override
    public void sendPacket(String channel, String payload) {
        // Text packet on the sakura: channel, or whatever channel the host maps.
        session.send(channel, payload);
    }
}
