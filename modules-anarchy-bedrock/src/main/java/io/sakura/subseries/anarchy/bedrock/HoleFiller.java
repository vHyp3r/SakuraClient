package io.sakura.subseries.anarchy.bedrock;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.NumberSetting;
import io.sakura.subseries.core.util.Timers;

/** Fills the one block holes near you so a player has nowhere to stand. */
@ModuleInfo(
        name = "HoleFiller",
        subseries = SubSeries.ANARCHY_BEDROCK,
        category = Category.COMBAT,
        risk = Risk.BLATANT,
        description = "Fills single block holes around you.")
public final class HoleFiller extends Module {
    private final NumberSetting radius = add(new NumberSetting("Radius", "Search radius, in blocks.", 4, 1, 8, 1));
    private final NumberSetting delay = add(new NumberSetting("Delay", "Milliseconds between fills.", 100, 20, 500, 10, "ms"));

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
                for (int dy = -1; dy <= 1; dy++) {
                    int x = cx + dx;
                    int y = cy + dy;
                    int z = cz + dz;
                    if (dx == 0 && dy == 0 && dz == 0) {
                        continue;
                    }
                    // The platform tells us which placed blocks failed, i.e. which cells were solid.
                    bridge.placeBlock(x, y, z, 1);
                    lastFill = now;
                    return;
                }
            }
        }
    }
}
