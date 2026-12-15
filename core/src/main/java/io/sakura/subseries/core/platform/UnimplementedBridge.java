package io.sakura.subseries.core.platform;

import io.sakura.subseries.core.Target;

import java.util.List;
import java.util.Optional;

/**
 * Base for a platform bridge that is not wired to the game yet. Every method throws with the
 * name of what is missing, so a half finished port fails loudly instead of quietly doing nothing.
 */
public abstract class UnimplementedBridge implements ClientBridge {

    protected final RuntimeException todo(String what) {
        return new UnsupportedOperationException(
                "Not wired to " + platformName() + " yet: " + what);
    }

    @Override
    public abstract Target target();

    @Override
    public abstract String platformName();

    @Override
    public Vec3 position() {
        throw todo("position");
    }

    @Override
    public Rotation rotation() {
        throw todo("rotation");
    }

    @Override
    public void setRotation(Rotation rotation, boolean silent) {
        throw todo("setRotation");
    }

    @Override
    public boolean onGround() {
        throw todo("onGround");
    }

    @Override
    public boolean sneaking() {
        throw todo("sneaking");
    }

    @Override
    public void setSneaking(boolean value) {
        throw todo("setSneaking");
    }

    @Override
    public boolean sprinting() {
        throw todo("sprinting");
    }

    @Override
    public void setSprinting(boolean value) {
        throw todo("setSprinting");
    }

    @Override
    public boolean moving() {
        throw todo("moving");
    }

    @Override
    public double reach() {
        throw todo("reach");
    }

    @Override
    public void setReach(double blocks) {
        throw todo("setReach");
    }

    @Override
    public double health() {
        throw todo("health");
    }

    @Override
    public void disconnect() {
        throw todo("disconnect");
    }

    @Override
    public List<EntityRef> entities(double radius) {
        throw todo("entities");
    }

    @Override
    public Optional<EntityRef> crosshair(double maxDistance) {
        throw todo("crosshair");
    }

    @Override
    public boolean hasSupport(double forwardOffset, double sideOffset) {
        throw todo("hasSupport");
    }

    @Override
    public String dimension() {
        throw todo("dimension");
    }

    @Override
    public int selectedSlot() {
        throw todo("selectedSlot");
    }

    @Override
    public void selectSlot(int slot) {
        throw todo("selectSlot");
    }

    @Override
    public boolean lineOfSight(Vec3 from, EntityRef target) {
        throw todo("lineOfSight");
    }

    @Override
    public int count(String itemId) {
        throw todo("count");
    }

    @Override
    public int findSlot(String itemId) {
        throw todo("findSlot");
    }

    @Override
    public boolean useSlot(int slot, boolean toOffhand) {
        throw todo("useSlot");
    }

    @Override
    public boolean swapOffhand(String itemId) {
        throw todo("swapOffhand");
    }

    @Override
    public void swing() {
        throw todo("swing");
    }

    @Override
    public void attack(EntityRef target) {
        throw todo("attack");
    }

    @Override
    public void jump() {
        throw todo("jump");
    }

    @Override
    public void useItem() {
        throw todo("useItem");
    }

    @Override
    public void placeBlock(int x, int y, int z, int face) {
        throw todo("placeBlock");
    }

    @Override
    public void breakBlock(int x, int y, int z) {
        throw todo("breakBlock");
    }

    @Override
    public void sendChat(String message) {
        throw todo("sendChat");
    }

    @Override
    public void sendPacket(String channel, String payload) {
        throw todo("sendPacket");
    }

    @Override
    public void setTimerMultiplier(double multiplier) {
        throw todo("setTimerMultiplier");
    }

    @Override
    public int fps() {
        throw todo("fps");
    }

    @Override
    public int ping() {
        throw todo("ping");
    }

    @Override
    public List<Integer> armorDurability() {
        throw todo("armorDurability");
    }

    @Override
    public List<Effect> effects() {
        throw todo("effects");
    }

    @Override
    public void setZoom(double multiplier) {
        throw todo("setZoom");
    }

    @Override
    public void notify(String message) {
        System.out.println("[Sakura] " + message);
    }

    @Override
    public HudRenderer hud() {
        return HudRenderer.NOOP;
    }
}
