package io.sakura.subseries.legit;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.NumberSetting;

import java.util.List;

/** Lists the durability left on each armour piece. */
@ModuleInfo(
        name = "ArmorHud",
        subseries = SubSeries.LEGIT,
        category = Category.HUD,
        risk = Risk.NONE,
        description = "Shows how much durability your armour has left.")
public final class ArmorHud extends Module {
    private final NumberSetting x = add(new NumberSetting("X", "Screen X position.", 400, 0, 1900, 1));
    private final NumberSetting y = add(new NumberSetting("Y", "Screen Y position.", 20, 0, 1000, 1));

    @Override
    public void render(ModuleContext ctx) {
        List<Integer> durability = ctx.bridge().armorDurability();
        String[] names = {"Head", "Chest", "Legs", "Feet"};
        for (int i = 0; i < Math.min(4, durability.size()); i++) {
            int left = durability.get(i);
            String text = names[i] + ": " + (left < 0 ? "-" : left);
            ctx.hud().text(text, x.asFloat(), y.asFloat() + i * 10, 1.0F,
                    left >= 0 && left < 20 ? 0xFFFF4040 : 0xFFFFFFFF);
        }
    }
}
