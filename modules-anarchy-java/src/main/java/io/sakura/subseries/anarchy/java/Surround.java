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

import java.util.List;

/** Places obsidian around your feet to block crystal damage. */
@ModuleInfo(
        name = "Surround",
        subseries = SubSeries.ANARCHY_JAVA,
        category = Category.COMBAT,
        risk = Risk.BLATANT,
        description = "Wraps your feet in obsidian against crystals.")
public final class Surround extends Module {
    private final NumberSetting delay = add(new NumberSetting("Delay", "Milliseconds between placements.", 50, 0, 500, 10, "ms"));
    private final BoolSetting extend = add(new BoolSetting("Extend", "Also cover head level.", true));
    private final String block = "minecraft:obsidian";

    private long lastPlace;
    private int index;

    private static final List<int[]> OFFSETS = List.of(
            new int[]{1, 0}, new int[]{-1, 0}, new int[]{0, 1}, new int[]{0, -1});

    @Override
    public void tick(ModuleContext ctx) {
        long now = System.currentTimeMillis();
        if (!Timers.elapsed(now, lastPlace, Math.round(delay.get()))) {
            return;
        }
        var bridge = ctx.bridge();
        if (bridge.count(block) == 0) {
            return;
        }
        var pos = bridge.position();
        int x = (int) Math.floor(pos.x());
        int y = (int) Math.floor(pos.y());
        int z = (int) Math.floor(pos.z());
        int[] side = OFFSETS.get(index % OFFSETS.size());
        bridge.placeBlock(x + side[0], y, z + side[1], 1);
        if (extend.get()) {
            bridge.placeBlock(x + side[0], y + 1, z + side[1], 1);
        }
        index++;
        lastPlace = now;
    }

    @Override
    protected void onDisable() {
        index = 0;
    }
}
