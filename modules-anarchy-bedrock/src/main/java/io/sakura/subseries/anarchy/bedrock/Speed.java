package io.sakura.subseries.anarchy.bedrock;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.ModeSetting;
import io.sakura.subseries.core.setting.NumberSetting;

/** Moves faster than a player can. */
@ModuleInfo(
        name = "Speed",
        subseries = SubSeries.ANARCHY_BEDROCK,
        category = Category.MOVEMENT,
        risk = Risk.BLATANT,
        description = "Raises your movement speed on the ground.")
public final class Speed extends Module {
    private final NumberSetting multiplier = add(new NumberSetting("Multiplier", "Speed multiplier.", 1.4, 1.0, 3.0, 0.05));
    private final ModeSetting mode = add(new ModeSetting("Mode", "Where the speed comes from.",
            "Ground", "Ground", "Strafe", "Timer"));

    @Override
    public void tick(ModuleContext ctx) {
        var bridge = ctx.bridge();
        if (!bridge.moving()) {
            if (mode.is("Timer")) {
                bridge.setTimerMultiplier(1.0);
            }
            return;
        }
        if (mode.is("Timer")) {
            bridge.setTimerMultiplier(multiplier.get());
        } else {
            bridge.setSprinting(true);
            bridge.sendPacket("sakura:speed", "mode=" + mode.get().toLowerCase() + ";mult=" + multiplier.asText());
        }
    }

    @Override
    protected void onDisable() {
        // The platform resets the timer multiplier when the module turns off.
    }
}
