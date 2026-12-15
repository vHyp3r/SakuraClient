package io.sakura.subseries.modern.bedrock;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.NumberSetting;

/** Shoots the bow at your feet to push yourself forward. */
@ModuleInfo(
        name = "AutoBowBoost",
        subseries = SubSeries.MODERN_BEDROCK,
        category = Category.MOVEMENT,
        risk = Risk.HIGH,
        description = "Fires a bow straight down for the knockback boost.")
public final class AutoBowBoost extends Module {
    private static final String BOW = "minecraft:bow";

    private final NumberSetting pitch = add(new NumberSetting("Pitch", "Look angle used for the shot.", 89, 60, 90, 1, "deg"));
    private final NumberSetting charge = add(new NumberSetting("Charge", "Milliseconds the bow is held.", 800, 200, 2000, 50, "ms"));
    private final NumberSetting delay = add(new NumberSetting("Delay", "Milliseconds between boosts.", 1500, 500, 5000, 100, "ms"));

    private long chargeAt = -1;
    private long releaseAt = -1;
    private long lastBoost;

    @Override
    public void tick(ModuleContext ctx) {
        long now = System.currentTimeMillis();
        var bridge = ctx.bridge();
        if (!bridge.moving() || chargeAt > 0) {
            if (releaseAt < 0) {
                return;
            }
        }
        if (chargeAt < 0 && releaseAt < 0) {
            if (!io.sakura.subseries.core.util.Timers.elapsed(now, lastBoost, Math.round(delay.get()))) {
                return;
            }
            if (bridge.count(BOW) == 0) {
                return;
            }
            int slot = bridge.findSlot(BOW);
            if (slot < 0) {
                return;
            }
            bridge.selectSlot(slot);
            bridge.setRotation(new io.sakura.subseries.core.platform.Rotation(bridge.rotation().yaw(), pitch.asFloat()), true);
            bridge.useItem();
            chargeAt = now;
            releaseAt = now + Math.round(charge.get());
            return;
        }
        if (releaseAt > 0 && now >= releaseAt) {
            bridge.useItem();
            chargeAt = -1;
            releaseAt = -1;
            lastBoost = now;
        }
    }

    @Override
    protected void onDisable() {
        chargeAt = -1;
        releaseAt = -1;
    }
}
