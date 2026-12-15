package io.sakura.subseries.ghost;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.AttackListener;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.NumberSetting;

/** Lets go of sprint for a moment on each hit, the way a player taps W. */
@ModuleInfo(
        name = "WTap",
        subseries = SubSeries.GHOST,
        category = Category.COMBAT,
        risk = Risk.MEDIUM,
        description = "Release sprint for a short moment after you hit, so knockback lands better.")
public final class WTap extends Module implements AttackListener {
    private final NumberSetting hold = add(new NumberSetting("Hold", "Milliseconds without sprint.", 90, 20, 400, 10, "ms"));
    private final NumberSetting chance = add(new NumberSetting("Chance", "How often it triggers.", 100, 0, 100, 5, "%"));

    private long releaseUntil;
    private boolean released;

    @Override
    public void onAttack(ModuleContext ctx) {
        if (Math.random() * 100 > chance.get()) {
            return;
        }
        if (!ctx.bridge().sprinting()) {
            return;
        }
        ctx.bridge().setSprinting(false);
        released = true;
        releaseUntil = System.currentTimeMillis() + hold.asLong();
    }

    @Override
    public void tick(ModuleContext ctx) {
        if (released && System.currentTimeMillis() >= releaseUntil) {
            ctx.bridge().setSprinting(true);
            released = false;
        }
    }

    @Override
    protected void onDisable() {
        released = false;
    }
}
