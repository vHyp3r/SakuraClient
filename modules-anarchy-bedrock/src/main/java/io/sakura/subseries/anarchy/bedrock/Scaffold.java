package io.sakura.subseries.anarchy.bedrock;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.BoolSetting;
import io.sakura.subseries.core.setting.NumberSetting;
import io.sakura.subseries.core.util.Timers;

/** Places a block under your feet while you walk. */
@ModuleInfo(
        name = "Scaffold",
        subseries = SubSeries.ANARCHY_BEDROCK,
        category = Category.MOVEMENT,
        risk = Risk.BLATANT,
        description = "Puts a block under you as you move, so you can walk over air.",
        key = 0)
public final class Scaffold extends Module {
    private final NumberSetting delay = add(new NumberSetting("Delay", "Milliseconds between placements.", 50, 0, 300, 10, "ms"));
    private final BoolSetting tower = add(new BoolSetting("Tower", "Place a block and jump to go straight up.", false));

    private long lastPlace;

    @Override
    public void tick(ModuleContext ctx) {
        long now = System.currentTimeMillis();
        if (!Timers.elapsed(now, lastPlace, Math.round(delay.get()))) {
            return;
        }
        var bridge = ctx.bridge();
        var pos = bridge.position();
        int x = (int) Math.floor(pos.x());
        int y = (int) Math.floor(pos.y()) - 1;
        int z = (int) Math.floor(pos.z());
        if (bridge.hasSupport(0, 0) && !tower.get()) {
            return;
        }
        lastPlace = now;
        bridge.placeBlock(x, y, z, 1);
    }
}
