package io.sakura.subseries.modern.bedrock;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.AttackListener;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.NumberSetting;

/** Swaps to a sword right after the mace lunge hits. */
@ModuleInfo(
        name = "LungeSwap",
        subseries = SubSeries.MODERN_BEDROCK,
        category = Category.COMBAT,
        risk = Risk.HIGH,
        description = "Puts your sword in hand after a mace lunge attack.")
public final class LungeSwap extends Module implements AttackListener {
    private static final String SWORD_SUFFIX = "_sword";

    private final NumberSetting delay = add(new NumberSetting("Delay", "Milliseconds before the swap.", 120, 0, 500, 10, "ms"));
    private final NumberSetting hold = add(new NumberSetting("Hold", "Milliseconds the sword stays in hand.", 600, 100, 2000, 50, "ms"));

    private long swapAt = -1;
    private long backAt = -1;
    private int previousSlot = -1;

    @Override
    public void onAttack(ModuleContext ctx) {
        if (swapAt > 0) {
            return;
        }
        swapAt = System.currentTimeMillis() + Math.round(delay.get());
        previousSlot = ctx.bridge().selectedSlot();
    }

    @Override
    public void tick(ModuleContext ctx) {
        if (swapAt < 0) {
            return;
        }
        long now = System.currentTimeMillis();
        var bridge = ctx.bridge();
        if (backAt < 0 && now >= swapAt) {
            int slot = findSword(bridge);
            if (slot < 0) {
                swapAt = -1;
                return;
            }
            bridge.selectSlot(slot);
            backAt = now + Math.round(hold.get());
            return;
        }
        if (backAt > 0 && now >= backAt) {
            if (previousSlot >= 0) {
                bridge.selectSlot(previousSlot);
            }
            swapAt = -1;
            backAt = -1;
        }
    }

    private int findSword(io.sakura.subseries.core.platform.ClientBridge bridge) {
        for (int slot = 0; slot < 9; slot++) {
            if (bridge.findSlot("minecraft:netherite_sword") == slot
                    || bridge.findSlot("minecraft:diamond_sword") == slot) {
                return slot;
            }
        }
        for (String id : new String[]{"minecraft:iron_sword", "minecraft:stone_sword"}) {
            int slot = bridge.findSlot(id);
            if (slot >= 0) {
                return slot;
            }
        }
        return -1;
    }

    @Override
    protected void onDisable() {
        swapAt = -1;
        backAt = -1;
    }
}
