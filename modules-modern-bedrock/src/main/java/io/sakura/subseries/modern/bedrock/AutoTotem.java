package io.sakura.subseries.modern.bedrock;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.NumberSetting;
import io.sakura.subseries.core.util.Timers;

/** Keeps a totem in your off hand at all times. */
@ModuleInfo(
        name = "AutoTotem",
        subseries = SubSeries.MODERN_BEDROCK,
        category = Category.INVENTORY,
        risk = Risk.HIGH,
        description = "Puts a totem in your off hand as soon as the last one pops.",
        key = 0)
public final class AutoTotem extends Module {
    private static final String TOTEM = "minecraft:totem_of_undying";

    private final NumberSetting delay = add(new NumberSetting("Delay", "Milliseconds between swaps.", 80, 0, 500, 10, "ms"));

    private long lastSwap;

    @Override
    public void tick(ModuleContext ctx) {
        long now = System.currentTimeMillis();
        if (!Timers.elapsed(now, lastSwap, Math.round(delay.get()))) {
            return;
        }
        var bridge = ctx.bridge();
        if (bridge.count(TOTEM) == 0) {
            return;
        }
        lastSwap = now;
        bridge.swapOffhand(TOTEM);
    }
}
