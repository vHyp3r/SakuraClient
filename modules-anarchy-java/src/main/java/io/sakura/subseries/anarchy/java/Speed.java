package io.sakura.subseries.anarchy.java;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.ModeSetting;
import io.sakura.subseries.core.setting.NumberSetting;

/** Moves faster than vanilla allows. */
@ModuleInfo(
        name = "Speed",
        subseries = SubSeries.ANARCHY_JAVA,
        category = Category.MOVEMENT,
        risk = Risk.BLATANT,
        description = "Raises your movement speed.")
public final class Speed extends Module {
    private final NumberSetting multiplier = add(new NumberSetting("Multiplier", "Speed multiplier.", 1.5, 1.0, 4.0, 0.05));
    private final ModeSetting mode = add(new ModeSetting("Mode", "Method used.",
            "Timer", "Timer", "Strafe", "LowHop"));

    @Override
    public void tick(ModuleContext ctx) {
        var bridge = ctx.bridge();
        if (!bridge.moving()) {
            return;
        }
        if (mode.is("Timer")) {
            bridge.setTimerMultiplier(multiplier.get());
        } else {
            bridge.sendPacket("sakura:speed", "mode=" + mode.get().toLowerCase() + ";mult=" + multiplier.asText());
        }
    }
}
