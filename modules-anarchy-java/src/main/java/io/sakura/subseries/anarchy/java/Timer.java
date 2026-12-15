package io.sakura.subseries.anarchy.java;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.NumberSetting;

/** Scales the tick speed of the client. */
@ModuleInfo(
        name = "Timer",
        subseries = SubSeries.ANARCHY_JAVA,
        category = Category.MISC,
        risk = Risk.BLATANT,
        description = "Changes the client tick rate.")
public final class Timer extends Module {
    private final NumberSetting speed = add(new NumberSetting("Speed", "Tick multiplier.", 1.1, 0.05, 5.0, 0.05));
    private final NumberSetting limit = add(new NumberSetting("Limit", "Highest value the key can add.", 2.0, 1.0, 5.0, 0.1));

    @Override
    public void tick(ModuleContext ctx) {
        ctx.bridge().setTimerMultiplier(Math.min(speed.get(), limit.get()));
    }
}
