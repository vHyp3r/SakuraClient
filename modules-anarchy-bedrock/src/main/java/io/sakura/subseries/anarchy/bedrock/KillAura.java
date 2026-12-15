package io.sakura.subseries.anarchy.bedrock;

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

/** Hits everything in range, without looking at it. For anarchy servers only. */
@ModuleInfo(
        name = "KillAura",
        subseries = SubSeries.ANARCHY_BEDROCK,
        category = Category.COMBAT,
        risk = Risk.BLATANT,
        description = "Attacks every entity in range on a timer. No rotation needed.",
        key = 82)
public final class KillAura extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", "Attack radius, in blocks.", 4.5, 1, 8, 0.1));
    private final NumberSetting cps = add(new NumberSetting("Cps", "Attacks per second.", 12, 1, 20, 0.5));
    private final BoolSetting playersOnly = add(new BoolSetting("PlayersOnly", "Ignore mobs.", true));
    private final BoolSetting swingPacket = add(new BoolSetting("Swing", "Send the arm swing as well.", true));

    private long lastAttack;

    @Override
    public void tick(ModuleContext ctx) {
        long now = System.currentTimeMillis();
        if (!Timers.elapsed(now, lastAttack, Timers.intervalMs(cps.get()))) {
            return;
        }
        var bridge = ctx.bridge();
        var target = Targeting.closest(bridge, range.get());
        if (target.isEmpty()) {
            return;
        }
        if (playersOnly.get() && !target.get().player()) {
            return;
        }
        lastAttack = now;
        if (swingPacket.get()) {
            bridge.swing();
        }
        bridge.attack(target.get());
    }
}
