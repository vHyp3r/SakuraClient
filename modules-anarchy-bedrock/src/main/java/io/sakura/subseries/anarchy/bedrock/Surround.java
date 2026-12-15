package io.sakura.subseries.anarchy.bedrock;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.BoolSetting;
import io.sakura.subseries.core.setting.ModeSetting;
import io.sakura.subseries.core.setting.NumberSetting;
import io.sakura.subseries.core.util.Timers;

/** Puts obsidian around your feet so a crystal cannot hit you. */
@ModuleInfo(
        name = "Surround",
        subseries = SubSeries.ANARCHY_BEDROCK,
        category = Category.COMBAT,
        risk = Risk.BLATANT,
        description = "Places blocks around your feet against crystal damage.")
public final class Surround extends Module {
    private final NumberSetting delay = add(new NumberSetting("Delay", "Milliseconds between placements.", 60, 0, 500, 10, "ms"));
    private final BoolSetting center = add(new BoolSetting("Center", "Move to the middle of the block first.", true));
    private final ModeSetting block = add(new ModeSetting("Block", "Block to place.",
            "Obsidian", "Obsidian", "CryingObsidian", "EnderChest"));

    private long lastPlace;

    private static final int[][] SIDES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    @Override
    public void tick(ModuleContext ctx) {
        long now = System.currentTimeMillis();
        if (!Timers.elapsed(now, lastPlace, Math.round(delay.get()))) {
            return;
        }
        var bridge = ctx.bridge();
        var base = bridge.position();
        int bx = (int) Math.floor(center.get() ? Math.round(base.x()) : base.x());
        int by = (int) Math.floor(base.y());
        int bz = (int) Math.floor(center.get() ? Math.round(base.z()) : base.z());
        for (int[] side : SIDES) {
            lastPlace = now;
            bridge.placeBlock(bx + side[0], by, bz + side[1], 1);
            return;
        }
    }
}
