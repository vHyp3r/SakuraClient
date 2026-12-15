package io.sakura.subseries.legit;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.NumberSetting;

/** Shows the frame rate in the top left corner. */
@ModuleInfo(
        name = "FpsDisplay",
        subseries = SubSeries.LEGIT,
        category = Category.HUD,
        risk = Risk.NONE,
        description = "Shows the current frame rate.")
public final class FpsDisplay extends Module {
    private final NumberSetting scale = add(new NumberSetting("Scale", "Text size.", 1.0, 0.5, 2.0, 0.1));

    @Override
    public void render(ModuleContext ctx) {
        ctx.hud().text(ctx.bridge().fps() + " FPS", 4, 4, scale.asFloat(), 0xFFFFFFFF);
    }
}
