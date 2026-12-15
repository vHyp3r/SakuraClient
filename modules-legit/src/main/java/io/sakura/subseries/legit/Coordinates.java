package io.sakura.subseries.legit;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.BoolSetting;
import io.sakura.subseries.core.setting.NumberSetting;

/** Shows the player coordinates. */
@ModuleInfo(
        name = "Coordinates",
        subseries = SubSeries.LEGIT,
        category = Category.HUD,
        risk = Risk.NONE,
        description = "Shows your X, Y and Z position, the same numbers F3 shows.")
public final class Coordinates extends Module {
    private final BoolSetting withNether = add(new BoolSetting("NetherConvert", "Also show the Nether position.", false));
    private final NumberSetting y = add(new NumberSetting("Y", "Screen Y position.", 40, 0, 900, 1));

    @Override
    public void render(ModuleContext ctx) {
        var pos = ctx.pos();
        String line = String.format("XYZ %.1f %.1f %.1f", pos.x(), pos.y(), pos.z());
        ctx.hud().text(line, 4, y.asFloat(), 1.0F, 0xFFFFFFFF);
        if (withNether.get()) {
            String nether = String.format("Nether %.1f %.1f %.1f", pos.x() / 8, pos.y(), pos.z() / 8);
            ctx.hud().text(nether, 4, y.asFloat() + 10, 1.0F, 0xFFAAAAAA);
        }
    }
}
