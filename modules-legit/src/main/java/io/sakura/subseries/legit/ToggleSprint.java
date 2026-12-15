package io.sakura.subseries.legit;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.BoolSetting;

/** Keeps sprint on while a movement key is held. Changes nothing the server cannot already do. */
@ModuleInfo(
        name = "ToggleSprint",
        subseries = SubSeries.LEGIT,
        category = Category.MOVEMENT,
        risk = Risk.NONE,
        description = "Holds sprint for you while you walk. Same result as holding the sprint key.",
        key = 0)
public final class ToggleSprint extends Module {
    private final BoolSetting onlyForward = add(new BoolSetting("OnlyForward", "Only sprint when moving forward.", true));

    @Override
    public void tick(ModuleContext ctx) {
        var bridge = ctx.bridge();
        if (bridge.sneaking()) {
            return;
        }
        if (bridge.moving() && !bridge.sprinting()) {
            bridge.setSprinting(true);
        } else if (!bridge.moving() && bridge.sprinting() && onlyForward.get()) {
            bridge.setSprinting(false);
        }
    }

    @Override
    public String status() {
        return enabled() ? "on" : "off";
    }
}
