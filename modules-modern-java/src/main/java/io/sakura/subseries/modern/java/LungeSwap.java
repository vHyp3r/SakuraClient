package io.sakura.subseries.modern.java;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.AttackListener;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.BoolSetting;
import io.sakura.subseries.core.setting.NumberSetting;

/** Swaps from mace to sword after the lunge. */
@ModuleInfo(
        name = "LungeSwap",
        subseries = SubSeries.MODERN_JAVA,
        category = Category.COMBAT,
        risk = Risk.HIGH,
        description = "Puts your sword in hand after a mace lunge attack.")
public final class LungeSwap extends Module implements AttackListener {
    private static final String[] SWORDS = {
            "minecraft:netherite_sword", "minecraft:diamond_sword",
            "minecraft:iron_sword", "minecraft:stone_sword", "minecraft:wooden_sword"};

    private final NumberSetting delay = add(new NumberSetting("Delay", "Milliseconds before the swap.", 120, 0, 500, 10, "ms"));
    private final NumberSetting hold = add(new NumberSetting("Hold", "Milliseconds the sword stays out.", 600, 100, 2000, 50, "ms"));
    private final BoolSetting onlyLunge = add(new BoolSetting("OnlyLunge", "Only swap after a mace hit.", true));

    private long swapAt = -1;
    private long backAt = -1;
    private int previousSlot = -1;

    @Override
    public void onAttack(ModuleContext ctx) {
        if (swapAt > 0 || onlyLunge.get() && ctx.bridge().findSlot("minecraft:mace") < 0) {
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
            int slot = -1;
            for (String id : SWORDS) {
                slot = bridge.findSlot(id);
                if (slot >= 0) {
                    break;
                }
            }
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

    @Override
    protected void onDisable() {
        swapAt = -1;
        backAt = -1;
    }
}
