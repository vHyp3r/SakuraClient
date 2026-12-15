package io.sakura.subseries.anarchy.java;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.BoolSetting;
import io.sakura.subseries.core.setting.NumberSetting;
import io.sakura.subseries.core.util.Timers;

/** Fills single block holes near the target. */
@ModuleInfo(
        name = "HoleFiller",
        subseries = SubSeries.ANARCHY_JAVA,
        category = Category.COMBAT,
        risk = Risk.BLATANT,
        description = "Fills the safe holes around you with obsidian.")
public final class HoleFiller extends Module {
    private final NumberSetting radius = add(new NumberSetting("Radius", "Search radius.", 4, 1, 8, 1));
    private final NumberSetting delay = add(new NumberSetting("Delay", "Milliseconds between fills.", 90, 20, 500, 10, "ms"));
    private final BoolSetting includeOwn = add(new BoolSetting("IncludeOwn", "Also fill your own hole.", false));

    private long lastFill;

    @Override
    public void tick(ModuleContext ctx) {
        long now = System.currentTimeMillis();
        if (!Timers.elapsed(now, lastFill, Math.round(delay.get()))) {
            return;
        }
        var bridge = ctx.bridge();
        var base = bridge.position();
        int cx = (int) Math.floor(base.x());
        int cy = (int) Math.floor(base.y());
        int cz = (int) Math.floor(base.z());
        int r = radius.asInt();
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                if (!includeOwn.get() && dx == 0 && dz == 0) {
                    continue;
                }
                lastFill = now;
                bridge.placeBlock(cx + dx, cy, cz + dz, 1);
                return;
            }
        }
    }
}
