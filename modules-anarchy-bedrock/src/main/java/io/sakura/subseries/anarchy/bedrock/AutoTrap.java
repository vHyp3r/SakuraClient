package io.sakura.subseries.anarchy.bedrock;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.NumberSetting;
import io.sakura.subseries.core.util.Targeting;
import io.sakura.subseries.core.util.Timers;

/** Wraps a target in obsidian so it cannot move. */
@ModuleInfo(
        name = "AutoTrap",
        subseries = SubSeries.ANARCHY_BEDROCK,
        category = Category.COMBAT,
        risk = Risk.BLATANT,
        description = "Places blocks around the closest player to hold it in place.")
public final class AutoTrap extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", "Target radius, in blocks.", 5, 2, 8, 0.5));
    private final NumberSetting delay = add(new NumberSetting("Delay", "Milliseconds between placements.", 80, 20, 500, 10, "ms"));

    private long lastPlace;

    @Override
    public void tick(ModuleContext ctx) {
        long now = System.currentTimeMillis();
        if (!Timers.elapsed(now, lastPlace, Math.round(delay.get()))) {
            return;
        }
        var bridge = ctx.bridge();
        var target = Targeting.closest(bridge, range.get());
        if (target.isEmpty()) {
            return;
        }
        var pos = target.get().position();
        int x = (int) Math.floor(pos.x());
        int y = (int) Math.floor(pos.y());
        int z = (int) Math.floor(pos.z());
        lastPlace = now;
        // Feet, head, and the four sides, in that order.
        bridge.placeBlock(x, y, z, 1);
        bridge.placeBlock(x, y + 1, z, 1);
        bridge.placeBlock(x + 1, y, z, 1);
        bridge.placeBlock(x - 1, y, z, 1);
        bridge.placeBlock(x, y, z + 1, 1);
        bridge.placeBlock(x, y, z - 1, 1);
    }
}
