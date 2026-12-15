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

/** Walks over air by placing blocks under your feet. */
@ModuleInfo(
        name = "Scaffold",
        subseries = SubSeries.ANARCHY_JAVA,
        category = Category.MOVEMENT,
        risk = Risk.BLATANT,
        description = "Places blocks under you while you move.")
public final class Scaffold extends Module {
    private final NumberSetting delay = add(new NumberSetting("Delay", "Milliseconds between placements.", 40, 0, 300, 10, "ms"));
    private final BoolSetting sprint = add(new BoolSetting("KeepSprint", "Stay sprinting while bridging.", true));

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
        int z = (int) Math.floor(pos.z());
        double ahead = 0.3;
        int ax = (int) Math.floor(pos.x() + Math.cos(Math.toRadians(bridge.rotation().yaw() + 90)) * ahead);
        int az = (int) Math.floor(pos.z() + Math.sin(Math.toRadians(bridge.rotation().yaw() + 90)) * ahead);
        lastPlace = now;
        bridge.placeBlock(ax, (int) Math.floor(pos.y()) - 1, az, 1);
        if (sprint.get()) {
            bridge.setSprinting(true);
        }
        // Fall back to the block you stand on when the forward place is not needed.
        if (x == ax && z == az && bridge.hasSupport(0, 0)) {
            bridge.placeBlock(x, (int) Math.floor(pos.y()) - 1, z, 1);
        }
    }
}
