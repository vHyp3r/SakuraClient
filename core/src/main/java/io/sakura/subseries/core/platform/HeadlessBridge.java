package io.sakura.subseries.core.platform;

import io.sakura.subseries.core.Target;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A stand-in game with no Minecraft classes. It lets the module logic run in a unit test, in a
 * headless run and in the self test, so a change can be checked without launching the game.
 */
public final class HeadlessBridge implements ClientBridge {
    public final List<String> messages = new ArrayList<>();
    public final List<String> actions = new ArrayList<>();
    public final List<EntityRef> world = new ArrayList<>();
    public final Map<Integer, String> hotbar = new LinkedHashMap<>();

    private final Target target;
    private Vec3 position = new Vec3(0, 64, 0);
    private Rotation rotation = new Rotation(0, 0);
    private Rotation silentRotation;
    private boolean onGround = true;
    private boolean sneaking;
    private boolean sprinting;
    private boolean moving;
    private double reach = 3.0;
    private boolean support = true;
    private double timer = 1.0;
    private int selectedSlot;
    private final HudRenderer hud;
    private int hudDraws;

    public HeadlessBridge(Target target) {
        this.target = target;
        this.hud = new HudRenderer() {
            @Override
            public void text(String text, float x, float y, float scale, int color) {
                hudDraws++;
            }

            @Override
            public void rect(float x, float y, float width, float height, int color) {
                hudDraws++;
            }

            @Override
            public void outline(float x, float y, float width, float height, float thickness, int color) {
                hudDraws++;
            }

            @Override
            public void box(Vec3 min, Vec3 max, int color) {
                hudDraws++;
            }

            @Override
            public void item(String itemId, float x, float y, float scale) {
                hudDraws++;
            }

            @Override
            public float textWidth(String text, float scale) {
                return text.length() * 6.0F * scale;
            }

            @Override
            public float screenWidth() {
                return 1920.0F;
            }

            @Override
            public float screenHeight() {
                return 1080.0F;
            }
        };
    }

    public int hudDraws() {
        return hudDraws;
    }

    public Rotation silentRotation() {
        return silentRotation;
    }

    public double timerMultiplier() {
        return timer;
    }

    public HeadlessBridge at(double x, double y, double z) {
        position = new Vec3(x, y, z);
        return this;
    }

    public HeadlessBridge looking(float yaw, float pitch) {
        rotation = new Rotation(yaw, pitch);
        return this;
    }

    public HeadlessBridge support(boolean value) {
        support = value;
        return this;
    }

    public HeadlessBridge entity(EntityRef ref) {
        world.add(ref);
        return this;
    }

    public HeadlessBridge item(int slot, String itemId) {
        hotbar.put(slot, itemId);
        return this;
    }

    @Override
    public Target target() {
        return target;
    }

    @Override
    public String platformName() {
        return "Headless";
    }

    @Override
    public Vec3 position() {
        return position;
    }

    @Override
    public Rotation rotation() {
        return rotation;
    }

    @Override
    public void setRotation(Rotation newRotation, boolean silent) {
        if (silent) {
            silentRotation = newRotation;
        } else {
            rotation = newRotation;
            silentRotation = newRotation;
        }
    }

    @Override
    public boolean onGround() {
        return onGround;
    }

    @Override
    public boolean sneaking() {
        return sneaking;
    }

    @Override
    public void setSneaking(boolean value) {
        sneaking = value;
    }

    @Override
    public boolean sprinting() {
        return sprinting;
    }

    @Override
    public void setSprinting(boolean value) {
        sprinting = value;
    }

    @Override
    public boolean moving() {
        return moving;
    }

    public HeadlessBridge moving(boolean value) {
        moving = value;
        return this;
    }

    @Override
    public double reach() {
        return reach;
    }

    @Override
    public void setReach(double blocks) {
        reach = blocks;
    }

    @Override
    public double health() {
        return 20.0;
    }

    @Override
    public void disconnect() {
        actions.add("disconnect");
    }

    @Override
    public List<EntityRef> entities(double radius) {
        List<EntityRef> out = new ArrayList<>();
        for (EntityRef ref : world) {
            if (ref.position().distance(position) <= radius) {
                out.add(ref);
            }
        }
        return out;
    }

    @Override
    public Optional<EntityRef> crosshair(double maxDistance) {
        return entities(maxDistance).stream().findFirst();
    }

    @Override
    public boolean hasSupport(double forwardOffset, double sideOffset) {
        return support;
    }

    @Override
    public boolean lineOfSight(Vec3 from, EntityRef targetEntity) {
        return true;
    }

    @Override
    public String dimension() {
        return "minecraft:overworld";
    }

    @Override
    public int selectedSlot() {
        return selectedSlot;
    }

    @Override
    public void selectSlot(int slot) {
        selectedSlot = slot;
    }

    @Override
    public int count(String itemId) {
        return (int) hotbar.values().stream().filter(itemId::equals).count();
    }

    @Override
    public int findSlot(String itemId) {
        for (Map.Entry<Integer, String> e : hotbar.entrySet()) {
            if (e.getValue().equals(itemId)) {
                return e.getKey();
            }
        }
        return -1;
    }

    @Override
    public boolean useSlot(int slot, boolean toOffhand) {
        if (!hotbar.containsKey(slot)) {
            return false;
        }
        actions.add((toOffhand ? "swap " : "use ") + hotbar.get(slot) + " slot " + slot);
        return true;
    }

    @Override
    public boolean swapOffhand(String itemId) {
        int slot = findSlot(itemId);
        return slot >= 0 && useSlot(slot, true);
    }

    @Override
    public void swing() {
        actions.add("swing");
    }

    @Override
    public void attack(EntityRef targetEntity) {
        actions.add("attack " + targetEntity.name());
    }

    @Override
    public void useItem() {
        actions.add("use");
    }

    @Override
    public void jump() {
        actions.add("jump");
    }

    @Override
    public void placeBlock(int x, int y, int z, int face) {
        actions.add("place " + x + " " + y + " " + z + " face " + face);
    }

    @Override
    public void breakBlock(int x, int y, int z) {
        actions.add("break " + x + " " + y + " " + z);
    }

    @Override
    public void sendChat(String message) {
        actions.add("chat " + message);
    }

    @Override
    public void sendPacket(String channel, String payload) {
        actions.add("packet " + channel + " " + payload);
    }

    @Override
    public void setTimerMultiplier(double multiplier) {
        timer = multiplier;
    }

    @Override
    public int fps() {
        return 60;
    }

    @Override
    public int ping() {
        return 42;
    }

    @Override
    public List<Integer> armorDurability() {
        return List.of(120, 80, 60, 45);
    }

    @Override
    public List<Effect> effects() {
        return List.of(new Effect("minecraft:speed", 1, 80));
    }

    @Override
    public void setZoom(double multiplier) {
        actions.add("zoom " + multiplier);
    }

    @Override
    public void notify(String message) {
        messages.add(message);
    }

    @Override
    public HudRenderer hud() {
        return hud;
    }
}
