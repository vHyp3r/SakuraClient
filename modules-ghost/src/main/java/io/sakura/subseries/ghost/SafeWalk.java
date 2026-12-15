package io.sakura.subseries.ghost;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.ModeSetting;
import io.sakura.subseries.core.setting.NumberSetting;

/** Stops you from walking off a block edge. */
@ModuleInfo(
        name = "SafeWalk",
        subseries = SubSeries.GHOST,
        category = Category.MOVEMENT,
        risk = Risk.MEDIUM,
        description = "Sneaks near block edges so you do not fall off.")
public final class SafeWalk extends Module {
    private final NumberSetting reach = add(new NumberSetting("Reach", "Edge test distance, in blocks.", 0.3, 0.1, 0.6, 0.05));
    private final ModeSetting mode = add(new ModeSetting("Mode", "Sneak, or hold position.", "Sneak", "Sneak", "Hold"));

    @Override
    public void tick(ModuleContext ctx) {
        var bridge = ctx.bridge();
        if (!bridge.moving() || !bridge.onGround()) {
            return;
        }
        double r = reach.get();
        boolean supported = bridge.hasSupport(r, 0)
                && bridge.hasSupport(r, 0.3) && bridge.hasSupport(r, -0.3)
                && bridge.hasSupport(0, 0.3) && bridge.hasSupport(0, -0.3);
        if (supported) {
            if (bridge.sneaking()) {
                bridge.setSneaking(false);
            }
            return;
        }
        if (mode.is("Sneak")) {
            bridge.setSneaking(true);
        }
        // "Hold" mode is handled by the platform, which can freeze movement input.
    }

    @Override
    protected void onDisable() {
        // The platform clears the sneak state on disable.
    }
}
