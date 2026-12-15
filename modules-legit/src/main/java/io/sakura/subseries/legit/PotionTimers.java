package io.sakura.subseries.legit;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.NumberSetting;

/** Shows active status effects with the time left. */
@ModuleInfo(
        name = "PotionTimers",
        subseries = SubSeries.LEGIT,
        category = Category.HUD,
        risk = Risk.NONE,
        description = "Lists your active potion effects and the time left on each.")
public final class PotionTimers extends Module {
    private final NumberSetting x = add(new NumberSetting("X", "Screen X position.", 600, 0, 1900, 1));
    private final NumberSetting y = add(new NumberSetting("Y", "Screen Y position.", 20, 0, 1000, 1));

    @Override
    public void render(ModuleContext ctx) {
        int i = 0;
        for (var effect : ctx.bridge().effects()) {
            ctx.hud().text(effect.display(), x.asFloat(), y.asFloat() + i * 10, 1.0F, 0xFF7CFC9A);
            i++;
        }
    }
}
