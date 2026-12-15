package io.sakura.subseries.modern.java;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.BoolSetting;
import io.sakura.subseries.core.setting.NumberSetting;
import io.sakura.subseries.core.util.Targeting;
import io.sakura.subseries.core.util.Timers;

/** Hits whatever your crosshair touches. */
@ModuleInfo(
        name = "TriggerBot",
        subseries = SubSeries.MODERN_JAVA,
        category = Category.COMBAT,
        risk = Risk.HIGH,
        description = "Hits the entity under your crosshair.")
public final class TriggerBot extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", "Maximum hit distance.", 3.0, 1, 6, 0.1));
    private final NumberSetting delay = add(new NumberSetting("Delay", "Milliseconds between hits.", 90, 0, 500, 10, "ms"));
    private final NumberSetting slack = add(new NumberSetting("Slack", "Degrees of aim error allowed.", 1.5, 0.25, 8, 0.25, "deg"));
    private final BoolSetting playersOnly = add(new BoolSetting("PlayersOnly", "Ignore mobs.", true));

    private long lastHit;

    @Override
    public void tick(ModuleContext ctx) {
        long now = System.currentTimeMillis();
        if (!Timers.elapsed(now, lastHit, Math.round(delay.get()))) {
            return;
        }
        var bridge = ctx.bridge();
        var target = bridge.crosshair(range.get());
        if (target.isEmpty() || (playersOnly.get() && !target.get().player())) {
            return;
        }
        if (!Targeting.isLookingAt(bridge, target.get(), slack.get())) {
            return;
        }
        lastHit = now;
        bridge.swing();
        bridge.attack(target.get());
    }
}
