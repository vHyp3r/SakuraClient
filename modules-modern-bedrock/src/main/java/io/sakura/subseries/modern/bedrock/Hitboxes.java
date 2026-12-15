package io.sakura.subseries.modern.bedrock;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.BoolSetting;
import io.sakura.subseries.core.setting.ModeSetting;
import io.sakura.subseries.core.setting.NumberSetting;

/** Draws entity hitboxes. */
@ModuleInfo(
        name = "Hitboxes",
        subseries = SubSeries.MODERN_BEDROCK,
        category = Category.RENDER,
        risk = Risk.LOW,
        description = "Shows entity hitboxes with a colour per kind of entity.")
public final class Hitboxes extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", "Draw distance.", 24, 4, 64, 1));
    private final NumberSetting expand = add(new NumberSetting("Expand", "Grow the box, in blocks.", 0.0, 0.0, 0.5, 0.01));
    private final BoolSetting playersOnly = add(new BoolSetting("PlayersOnly", "Skip mobs.", false));
    private final ModeSetting colour = add(new ModeSetting("Colour", "Box colour.",
            "Cyan", "Cyan", "Red", "White", "Green"));

    @Override
    public void render(ModuleContext ctx) {
        int argb = switch (colour.get()) {
            case "Red" -> 0xFFFF4444;
            case "White" -> 0xFFFFFFFF;
            case "Green" -> 0xFF44FF66;
            default -> 0xFF3FD8FF;
        };
        double grow = expand.get();
        for (var entity : ctx.bridge().entities(range.get())) {
            if (playersOnly.get() && !entity.player()) {
                continue;
            }
            var base = entity.position();
            ctx.hud().box(base.add(-0.3 - grow, -grow, -0.3 - grow),
                    base.add(0.3 + grow, 1.8 + grow, 0.3 + grow), argb);
        }
    }
}
