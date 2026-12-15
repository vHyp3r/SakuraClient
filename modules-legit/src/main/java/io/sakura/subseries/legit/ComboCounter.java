package io.sakura.subseries.legit;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.AttackListener;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.NumberSetting;

/** Counts the hits you land in a row. Display only. */
@ModuleInfo(
        name = "ComboCounter",
        subseries = SubSeries.LEGIT,
        category = Category.HUD,
        risk = Risk.NONE,
        description = "Counts how many hits you land in a row.")
public final class ComboCounter extends Module implements AttackListener {
    private final NumberSetting timeout = add(new NumberSetting("Timeout", "Seconds until the combo resets.", 4, 1, 15, 1));
    private final NumberSetting x = add(new NumberSetting("X", "Screen X position.", 300, 0, 1900, 1));
    private final NumberSetting y = add(new NumberSetting("Y", "Screen Y position.", 200, 0, 1000, 1));

    private int combo;
    private long lastHitAt;

    @Override
    public void onAttack(ModuleContext ctx) {
        if (System.currentTimeMillis() - lastHitAt > timeout.get() * 1000) {
            combo = 0;
        }
        combo++;
        lastHitAt = System.currentTimeMillis();
    }

    @Override
    public void render(ModuleContext ctx) {
        if (combo <= 0) {
            return;
        }
        if (System.currentTimeMillis() - lastHitAt > timeout.get() * 1000) {
            combo = 0;
            return;
        }
        ctx.hud().text(combo + " hit combo", x.asFloat(), y.asFloat(), 1.2F, 0xFFFFD86B);
    }

    @Override
    public String status() {
        return combo + " hits";
    }
}
