package io.sakura.subseries.anarchy.bedrock;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.NumberSetting;

/** Runs the game tick faster. */
@ModuleInfo(
        name = "Timer",
        subseries = SubSeries.ANARCHY_BEDROCK,
        category = Category.MISC,
        risk = Risk.BLATANT,
        description = "Scales the client tick speed.")
public final class Timer extends Module {
    private final NumberSetting speed = add(new NumberSetting("Speed", "Tick multiplier.", 1.2, 0.1, 5.0, 0.05));

    @Override
    public void tick(ModuleContext ctx) {
        ctx.bridge().setTimerMultiplier(speed.get());
    }

    @Override
    protected void onDisable() {
        // The platform puts the multiplier back to 1.0 when the module turns off.
    }
}
