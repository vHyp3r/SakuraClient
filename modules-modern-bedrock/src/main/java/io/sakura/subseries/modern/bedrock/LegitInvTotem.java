package io.sakura.subseries.modern.bedrock;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.BoolSetting;
import io.sakura.subseries.core.setting.NumberSetting;
import io.sakura.subseries.core.util.Timers;

/** Moves a totem to the off hand the slow way, with a pause that looks like a player. */
@ModuleInfo(
        name = "LegitInvTotem",
        subseries = SubSeries.MODERN_BEDROCK,
        category = Category.INVENTORY,
        risk = Risk.MEDIUM,
        description = "Swaps a totem into your off hand with a human delay.")
public final class LegitInvTotem extends Module {
    private static final String TOTEM = "minecraft:totem_of_undying";

    private final NumberSetting delay = add(new NumberSetting("Delay", "Milliseconds before the swap.", 250, 60, 1000, 20, "ms"));
    private final NumberSetting check = add(new NumberSetting("Check", "Milliseconds between checks.", 500, 100, 2000, 50, "ms"));
    private final BoolSetting onlyLow = add(new BoolSetting("OnlyLowHealth", "Wait until your health is low.", true));
    private final NumberSetting health = add(new NumberSetting("Health", "Swap below this health, in hearts.", 8, 1, 20, 0.5));

    private long lastCheck;
    private long swapAt;

    @Override
    public void tick(ModuleContext ctx) {
        long now = System.currentTimeMillis();
        if (!Timers.elapsed(now, lastCheck, Math.round(check.get()))) {
            return;
        }
        lastCheck = now;
        var bridge = ctx.bridge();
        if (onlyLow.get() && bridge.health() > health.get()) {
            return;
        }
        if (bridge.count(TOTEM) == 0) {
            return;
        }
        if (swapAt == 0) {
            swapAt = now + holdDelay();
            return;
        }
        if (now >= swapAt) {
            bridge.swapOffhand(TOTEM);
            swapAt = 0;
        }
    }

    private long holdDelay() {
        return Math.round(delay.get() + Math.random() * delay.get() * 0.5);
    }

    @Override
    protected void onDisable() {
        swapAt = 0;
    }
}
