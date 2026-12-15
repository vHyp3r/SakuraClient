package io.sakura.subseries.ghost;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.BoolSetting;
import io.sakura.subseries.core.setting.NumberSetting;
import io.sakura.subseries.core.util.Timers;

/** Clicks for you at a rate you set, with timing spread so the intervals are not identical. */
@ModuleInfo(
        name = "AutoClicker",
        subseries = SubSeries.GHOST,
        category = Category.COMBAT,
        risk = Risk.MEDIUM,
        description = "Clicks for you. Rate and timing spread are yours to set.",
        key = 0)
public final class AutoClicker extends Module {
    private final NumberSetting cps = add(new NumberSetting("Cps", "Clicks per second.", 10.0, 1, 20, 0.5));
    private final NumberSetting spread = add(new NumberSetting("Spread", "Timing randomness in percent.", 25, 0, 90, 5, "%"));
    private final BoolSetting onlyEntity = add(new BoolSetting("OnlyOnEntity", "Only click when an entity is in front of you.", true));
    private final NumberSetting range = add(new NumberSetting("Range", "Entity search radius.", 3.0, 1, 6, 0.1));

    private long lastClick;

    @Override
    protected void onEnable() {
        lastClick = 0;
    }

    @Override
    public void tick(ModuleContext ctx) {
        long now = System.currentTimeMillis();
        if (!Timers.elapsed(now, lastClick, Timers.jittered(cps.get(), spread.get()))) {
            return;
        }
        lastClick = now;
        var bridge = ctx.bridge();
        var target = bridge.crosshair(range.get());
        if (target.isPresent()) {
            bridge.attack(target.get());
        } else if (!onlyEntity.get()) {
            bridge.swing();
        }
    }
}
