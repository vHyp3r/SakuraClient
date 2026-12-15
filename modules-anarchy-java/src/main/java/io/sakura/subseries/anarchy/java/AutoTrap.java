package io.sakura.subseries.anarchy.java;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.NumberSetting;
import io.sakura.subseries.core.util.Targeting;
import io.sakura.subseries.core.util.Timers;

/** Boxes a player in with obsidian. */
@ModuleInfo(
        name = "AutoTrap",
        subseries = SubSeries.ANARCHY_JAVA,
        category = Category.COMBAT,
        risk = Risk.BLATANT,
        description = "Places obsidian around the closest player.")
public final class AutoTrap extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", "Target radius.", 5, 2, 8, 0.5));
    private final NumberSetting delay = add(new NumberSetting("Delay", "Milliseconds between placements.", 70, 20, 500, 10, "ms"));

    private long lastPlace;

    @Override
    public void tick(ModuleContext ctx) {
        long now = System.currentTimeMillis();
        if (!Timers.elapsed(now, lastPlace, Math.round(delay.get()))) {
            return;
        }
        var bridge = ctx.bridge();
        var target = Targeting.closest(bridge, range.get());
        if (target.isEmpty() || !target.get().player()) {
            return;
        }
        var pos = target.get().position();
        int x = (int) Math.floor(pos.x());
        int y = (int) Math.floor(pos.y());
        int z = (int) Math.floor(pos.z());
        lastPlace = now;
        bridge.placeBlock(x, y + 2, z, 1);
        bridge.placeBlock(x + 1, y, z, 1);
        bridge.placeBlock(x - 1, y, z, 1);
        bridge.placeBlock(x, y, z + 1, 1);
        bridge.placeBlock(x, y, z - 1, 1);
    }
}
