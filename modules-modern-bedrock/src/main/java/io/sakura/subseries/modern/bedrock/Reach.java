package io.sakura.subseries.modern.bedrock;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.NumberSetting;

/** Raises the attack reach. */
@ModuleInfo(
        name = "Reach",
        subseries = SubSeries.MODERN_BEDROCK,
        category = Category.COMBAT,
        risk = Risk.HIGH,
        description = "Extends how far you can hit from.")
public final class Reach extends Module {
    private final NumberSetting blocks = add(new NumberSetting("Blocks", "Attack reach in blocks.", 4.5, 3.0, 8.0, 0.1));

    @Override
    protected void onEnable() {
        // Applied on the first tick, because the bridge is not ready at construction.
    }

    @Override
    public void tick(ModuleContext ctx) {
        ctx.bridge().setReach(blocks.get());
    }

    @Override
    protected void onDisable() {
        // The platform puts reach back to 3.0 when the module turns off.
    }

    @Override
    public String status() {
        return blocks.asText() + " blocks";
    }
}
