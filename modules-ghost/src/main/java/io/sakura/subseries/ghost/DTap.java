package io.sakura.subseries.ghost;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.AttackListener;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.NumberSetting;

/** Drops and restarts sprint on a hit, which resets the sprint knockback. */
@ModuleInfo(
        name = "DTap",
        subseries = SubSeries.GHOST,
        category = Category.COMBAT,
        risk = Risk.MEDIUM,
        description = "Stop and restart sprint quickly after a hit, like a double tap.")
public final class DTap extends Module implements AttackListener {
    private final NumberSetting gap = add(new NumberSetting("Gap", "Milliseconds between stop and restart.", 60, 20, 250, 10, "ms"));
    private final NumberSetting delay = add(new NumberSetting("Delay", "Milliseconds to wait after the hit.", 0, 0, 200, 5, "ms"));

    private long stopAt;
    private long restartAt;
    private boolean waiting;
    private boolean stopped;

    @Override
    public void onAttack(ModuleContext ctx) {
        long now = System.currentTimeMillis();
        stopAt = now + delay.asLong();
        restartAt = stopAt + gap.asLong();
        waiting = true;
        stopped = false;
    }

    @Override
    public void tick(ModuleContext ctx) {
        if (!waiting) {
            return;
        }
        long now = System.currentTimeMillis();
        if (!stopped && now >= stopAt) {
            ctx.bridge().setSprinting(false);
            stopped = true;
        }
        if (stopped && now >= restartAt) {
            if (ctx.bridge().moving()) {
                ctx.bridge().setSprinting(true);
            }
            waiting = false;
        }
    }

    @Override
    protected void onDisable() {
        waiting = false;
        stopped = false;
    }
}
