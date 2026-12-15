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

/** Breaks the blocks a player in a hole hides behind. */
@ModuleInfo(
        name = "AutoCity",
        subseries = SubSeries.ANARCHY_JAVA,
        category = Category.COMBAT,
        risk = Risk.BLATANT,
        description = "Breaks the surround blocks of a trapped player.")
public final class AutoCity extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", "Target radius.", 5, 2, 8, 0.5));
    private final NumberSetting delay = add(new NumberSetting("Delay", "Milliseconds between breaks.", 120, 20, 500, 10, "ms"));

    private long lastBreak;

    private static final int[][] SIDES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    @Override
    public void tick(ModuleContext ctx) {
        long now = System.currentTimeMillis();
        if (!Timers.elapsed(now, lastBreak, Math.round(delay.get()))) {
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
        lastBreak = now;
        for (int[] side : SIDES) {
            bridge.breakBlock(x + side[0], y + 1, z + side[1]);
        }
    }
}
