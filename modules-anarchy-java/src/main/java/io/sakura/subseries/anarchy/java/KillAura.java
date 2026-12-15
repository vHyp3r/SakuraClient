package io.sakura.subseries.anarchy.java;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.BoolSetting;
import io.sakura.subseries.core.setting.ModeSetting;
import io.sakura.subseries.core.setting.NumberSetting;
import io.sakura.subseries.core.util.Targeting;
import io.sakura.subseries.core.util.Timers;

/** Rotates to the target and hits it. Built for 2b2t.org style servers where nothing is hidden. */
@ModuleInfo(
        name = "KillAura",
        subseries = SubSeries.ANARCHY_JAVA,
        category = Category.COMBAT,
        risk = Risk.BLATANT,
        description = "Faces the closest player and attacks it on a timer.",
        key = 82)
public final class KillAura extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", "Attack radius.", 4.5, 1, 6, 0.1));
    private final NumberSetting cps = add(new NumberSetting("Cps", "Attacks per second.", 14, 1, 20, 0.5));
    private final NumberSetting fov = add(new NumberSetting("Fov", "Target cone.", 180, 10, 360, 5, "deg"));
    private final ModeSetting rotation = add(new ModeSetting("Rotation", "Where the face turns.",
            "Server", "Server", "Client", "None"));
    private final BoolSetting playersOnly = add(new BoolSetting("PlayersOnly", "Ignore mobs.", true));

    private long lastAttack;

    @Override
    public void tick(ModuleContext ctx) {
        long now = System.currentTimeMillis();
        var bridge = ctx.bridge();
        var target = Targeting.best(bridge, range.get(), fov.get());
        if (target.isEmpty() || (playersOnly.get() && !target.get().player())) {
            return;
        }
        if (!rotation.is("None")) {
            bridge.setRotation(Targeting.rotationTo(bridge, target.get()), rotation.is("Server"));
        }
        if (!Timers.elapsed(now, lastAttack, Timers.intervalMs(cps.get()))) {
            return;
        }
        lastAttack = now;
        bridge.swing();
        bridge.attack(target.get());
    }
}
