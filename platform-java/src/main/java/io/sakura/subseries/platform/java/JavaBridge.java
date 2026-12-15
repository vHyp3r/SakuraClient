package io.sakura.subseries.platform.java;

import io.sakura.subseries.core.SakuraClient;
import io.sakura.subseries.core.Target;
import io.sakura.subseries.core.platform.ClientBridge;
import io.sakura.subseries.core.platform.EntityRef;
import io.sakura.subseries.core.platform.HudRenderer;
import io.sakura.subseries.core.platform.Rotation;
import io.sakura.subseries.core.platform.Vec3;
import io.sakura.subseries.core.platform.Effect;
import io.sakura.subseries.core.platform.UnimplementedBridge;

import java.util.AbstractList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.common.CustomPayloadC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.util.Identifier;

/** Bridge for Java Edition. It is the only place that talks to Minecraft game classes. */
public final class JavaBridge extends UnimplementedBridge implements ClientBridge {
    private ClientPlayerEntity player;
    private World world;
    private final HudRenderer hud = new JavaHud();
    private volatile SakuraClient sakura;

    public JavaBridge(ClientPlayerEntity player, World world) {
        if (player == null) throw new IllegalArgumentException("player must not be null");
        this.player = player;
        this.world = world != null ? world : player.getWorld();
    }

    void setSakura(SakuraClient sakura) {
        this.sakura = sakura;
    }

    // ---- tick / frame / input hooks called by mixins ----

    /** Called by MinecraftClientMixin.onTick. */
    public void tick(ClientPlayerEntity player, World world) {
        if (sakura == null) return;
        this.player = player;
        this.world = world != null ? world : player.getWorld();
        sakura.tick();
    }

    /** Called by MinecraftClientMixin.onRender. */
    public void frame() {
        if (sakura != null) sakura.frame();
    }

    /** Called by MinecraftClientMixin.onKey. Returns true when a module toggled. */
    public boolean key(int keyCode) {
        if (sakura == null) return false;
        return sakura.key(keyCode);
    }

    /** Called by MinecraftClientMixin.onChat. Returns true when the line was a client command. */
    public boolean chat(String message) {
        if (sakura == null) return false;
        return sakura.chat(message);
    }

    /** Called by ClientPlayerInteractionManagerMixin after an attack. */
    public void postAttack(PlayerEntity player, net.minecraft.util.hit.HitResult hitResult) {
        if (sakura == null) return;
        sakura.modules().postAttack(sakura.context());
    }

    // ---- ClientBridge overrides ----

    @Override
    public Target target() {
        return Target.JAVA;
    }

    @Override
    public String platformName() {
        return "Java 1.21.4";
    }

    @Override
    public Vec3 position() {
        Vec3d p = player.getPos();
        return new Vec3(p.x, p.y, p.z);
    }

    @Override
    public Vec3 eyePosition() {
        Vec3d p = player.getEyePos();
        return new Vec3(p.x, p.y, p.z);
    }

    @Override
    public Rotation rotation() {
        return new Rotation((float) Math.toDegrees(player.getYaw()), (float) Math.toDegrees(player.getPitch()));
    }

    @Override
    public void setRotation(Rotation rotation, boolean silent) {
        // 1.21.4: PlayerMoveC2SPacket is abstract; use LookAndOnGround (yaw, pitch, onGround, changeLook).
        playerNetwork().sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(
                rotation.yaw(), rotation.pitch(), player.isOnGround(), true));
        if (!silent) {
            player.setYaw(rotation.yaw());
            player.setPitch(rotation.pitch());
        }
    }

    @Override
    public boolean onGround() {
        return player.isOnGround();
    }

    @Override
    public boolean sneaking() {
        return player.isSneaking();
    }

    @Override
    public void setSneaking(boolean value) {
        player.setSneaking(value);
    }

    @Override
    public boolean sprinting() {
        return player.isSprinting();
    }

    @Override
    public void setSprinting(boolean value) {
        player.setSprinting(value);
    }

    @Override
    public boolean moving() {
        return false; // refined in-game: check movement keys via MinecraftClient
    }

    @Override
    public double reach() {
        return 5.0;
    }

    @Override
    public void setReach(double blocks) {
        // No client-side reach setter; modules compute reach locally.
    }

    @Override
    public double health() {
        return player.getHealth();
    }

    @Override
    public void disconnect() {
        MinecraftClient.getInstance().disconnect();
    }

    @Override
    public List<EntityRef> entities(double radius) {
        return List.of(); // refined in-game: use Level.getEntities with a predicate
    }

    @Override
    public Optional<EntityRef> crosshair(double maxDistance) {
        return Optional.empty();
    }

    @Override
    public boolean hasSupport(double forwardOffset, double sideOffset) {
        // refined in-game: check block solidity via Level#getBlockState
        return true;
    }

    @Override
    public boolean lineOfSight(Vec3 from, EntityRef target) {
        // 1.21.4 raycast API; refined in-game.
        return false;
    }

    @Override
    public String dimension() {
        return world.getRegistryKey().toString();
    }

    // ---- inventory ----

    @Override
    public int selectedSlot() {
        PlayerInventory inv = player.getInventory();
        return inv != null ? inv.selectedSlot : 0;
    }

    @Override
    public void selectSlot(int slot) {
        PlayerInventory inv = player.getInventory();
        if (inv != null) inv.selectedSlot = slot;
    }

    @Override
    public int count(String itemId) {
        int count = 0;
        PlayerInventory inv = player.getInventory();
        if (inv == null) return 0;
        for (int i = 0; i < inv.main.size(); i++) {
            ItemStack stack = inv.main.get(i);
            if (stack != null && stack.getItem() != null && getItemId(stack.getItem()).equals(itemId)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    @Override
    public int findSlot(String itemId) {
        PlayerInventory inv = player.getInventory();
        if (inv == null) return -1;
        for (int i = 0; i < inv.main.size(); i++) {
            ItemStack stack = inv.main.get(i);
            if (stack != null && stack.getItem() != null && getItemId(stack.getItem()).equals(itemId)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public boolean useSlot(int slot, boolean toOffhand) {
        PlayerInventory inv = player.getInventory();
        if (inv == null || slot < 0 || slot >= inv.main.size()) return false;
        ItemStack stack = inv.main.get(slot);
        if (stack.isEmpty()) return false;
        inv.main.set(slot, ItemStack.EMPTY);
        inv.selectedSlot = slot;
        if (toOffhand) {
            ItemStack off = inv.offHand.get(0);
            inv.offHand.set(0, stack);
            inv.main.set(slot, off);
            inv.selectedSlot = 0;
        }
        return true;
    }

    @Override
    public boolean swapOffhand(String itemId) {
        int slot = findSlot(itemId);
        if (slot < 0) return false;
        PlayerInventory inv = player.getInventory();
        ItemStack stack = inv.main.get(slot);
        if (stack.isEmpty()) return false;
        ItemStack off = inv.offHand.get(0);
        inv.offHand.set(0, stack);
        inv.main.set(slot, off);
        inv.selectedSlot = Math.max(0, slot);
        return true;
    }

    // ---- actions ----

    @Override
    public void swing() {
        player.swingHand(Hand.MAIN_HAND);
    }

    @Override
    public void attack(EntityRef target) {
        if (target.entity() instanceof Entity e) {
            player.attack(e);
        }
    }

    @Override
    public void useItem() {
        // 1.21.4: useItem(Hand) not available; stub — refined in-game.
    }

    @Override
    public void jump() {
        player.jump();
    }

    @Override
    public void placeBlock(int x, int y, int z, int face) {
        // 1.21.4: refined in-game; stub for now.
    }

    @Override
    public void breakBlock(int x, int y, int z) {
        // 1.21.4: refined in-game; stub for now.
    }

    @Override
    public void sendChat(String message) {
        if (message == null || message.isEmpty()) return;
        MinecraftClient client = getClient();
        if (client != null) {
            client.execute(() -> client.player.sendMessage(net.minecraft.text.Text.literal(message), false));
        }
    }

    @Override
    public void sendPacket(String channel, String payload) {
        // 1.21.4: plugin channel refined in-game; stub for now.
    }

    // ---- timing and display ----

    @Override
    public void setTimerMultiplier(double multiplier) {
        // not exposed in 1.21.4
    }

    @Override
    public int fps() {
        return getClient() != null ? getClient().getCurrentFps() : 0;
    }

    @Override
    public int ping() {
        // 1.21.4: ping refined in-game; returns 0 until wired.
        return 0;
    }

    @Override
    public List<Integer> armorDurability() {
        PlayerInventory inv = player.getInventory();
        if (inv == null) return List.of(-1, -1, -1, -1);
        int[] dur = new int[4];
        for (int i = 0; i < 4; i++) {
            ItemStack stack = inv.getArmorStack(i);
            dur[i] = stack.isEmpty() ? -1 : stack.getMaxDamage() - stack.getDamage();
        }
        return List.of(dur[0], dur[1], dur[2], dur[3]);
    }

    @Override
    public List<Effect> effects() {
        // TODO: wire to player.getStatusEffects() once the 1.21.4 API is confirmed in-game.
        return List.of();
    }

    @Override
    public void setZoom(double multiplier) {
        // 1.21.4: FOV adjusted via MinecraftClient options; refined in-game.
    }

    @Override
    public void notify(String message) {
        if (message == null || message.isEmpty()) return;
        MinecraftClient client = getClient();
        if (client != null) {
            client.execute(() -> client.player.sendMessage(net.minecraft.text.Text.literal(message), false));
        }
    }

    @Override
    public HudRenderer hud() {
        return hud;
    }

    // ---- internal helpers ----

    private ClientPlayNetworkHandler playerNetwork() {
        ClientPlayNetworkHandler nh = MinecraftClient.getInstance().getNetworkHandler();
        if (nh == null) throw todo("playerNetwork when offline");
        return nh;
    }

    private MinecraftClient getClient() {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c == null) throw todo("MinecraftClient.getInstance");
        return c;
    }

    private static String getItemId(Item item) {
        return net.minecraft.registry.Registries.ITEM.getId(item).toString();
    }

    private static EntityRef toRef(Entity e) {
        Vec3d pos = e.getPos();
        Vec3d vel = e.getVelocity();
        double hp = e instanceof LivingEntity le ? le.getHealth() : 20.0;
        boolean isPlayer = e instanceof ClientPlayerEntity;
        return new EntityRef(e.getUuid().hashCode(),
                e.getType().getName().getString(),
                new Vec3(pos.x, pos.y, pos.z),
                new Vec3(vel.x, vel.y, vel.z),
                hp, isPlayer, e.isAlive(), e);
    }

    private static class EntityList extends AbstractList<EntityRef> {
        private final java.util.List<Entity> list;
        EntityList(java.util.List<Entity> list) { this.list = list; }
        @Override public EntityRef get(int index) { return toRef(list.get(index)); }
        @Override public int size() { return list.size(); }
    }

    private static final class JavaHud implements HudRenderer {
        private static final HudRenderer NOOP = new JavaHud();
        @Override public void text(String text, float x, float y, float scale, int color) {}
        @Override public void rect(float x, float y, float w, float h, int color) {}
        @Override public void outline(float x, float y, float w, float h, float t, int color) {}
        @Override public void box(Vec3 min, Vec3 max, int color) {}
        @Override public void item(String id, float x, float y, float scale) {}
        @Override public float textWidth(String text, float scale) { return text.length() * 6.0F * scale; }
        @Override public float screenWidth() { return 1920.0F; }
        @Override public float screenHeight() { return 1080.0F; }
    }
}
