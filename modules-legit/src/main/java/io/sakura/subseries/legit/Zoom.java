package io.sakura.subseries.legit;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.BoolSetting;
import io.sakura.subseries.core.setting.NumberSetting;

/** OptiFine style zoom. It changes the camera only, not the game. */
@ModuleInfo(
        name = "Zoom",
        subseries = SubSeries.LEGIT,
        category = Category.RENDER,
        risk = Risk.NONE,
        description = "Zooms the camera while the key is held.",
        key = 90)
public final class Zoom extends Module {
    private final NumberSetting factor = add(new NumberSetting("Factor", "Lower is closer.", 0.25, 0.05, 1.0, 0.05));
    private final BoolSetting smooth = add(new BoolSetting("Smooth", "Move to the zoom level gradually.", true));

    @Override
    protected void onEnable() {
        // The platform reads the multiplier from the module while the key is held.
    }

    @Override
    public void tick(ModuleContext ctx) {
        ctx.bridge().setZoom(smooth.get() ? factor.get() * 1.1 : factor.get());
    }

    @Override
    protected void onDisable() {
        // Zoom is released by the platform when the module turns off.
    }

    public double zoomFactor() {
        return factor.get();
    }
}
