package io.sakura.subseries.modern.java;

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

/** Hits a crystal only when it sits on the target. */
@ModuleInfo(
        name = "AutoHitCrystal",
        subseries = SubSeries.MODERN_JAVA,
        category = Category.COMBAT,
        risk = Risk.HIGH,
        description = "Detonates a crystal only when it is on top of the target.")
public final class AutoHitCrystal extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", "Crystal reach.", 4.5, 1, 6, 0.1));
    private final NumberSetting delay = add(new NumberSetting("Delay", "Milliseconds between hits.", 110, 0, 1000, 10, "ms"));
    private final NumberSetting slack = add(new NumberSetting("AimSlack", "Degrees of aim error allowed.", 3, 0, 20, 0.5, "deg"));
    private final ModeSetting rotation = add(new ModeSetting("Rotation", "How the aim is handled.",
            "Silent", "Silent", "Client", "None"));
    private final BoolSetting playersOnly = add(new BoolSetting("PlayersOnly", "Ignore mobs.", true));

    private long lastHit;

    @Override
    public void tick(ModuleContext ctx) {
        long now = System.currentTimeMillis();
        if (!Timers.elapsed(now, lastHit, Math.round(delay.get()))) {
            return;
        }
        var bridge = ctx.bridge();
        var crystal = bridge.entities(range.get()).stream()
                .filter(e -> e.name().toLowerCase().contains("end_crystal"))
                .findFirst();
        if (crystal.isEmpty()) {
            return;
        }
        var target = Targeting.closest(bridge, range.get());
        if (target.isEmpty() || (playersOnly.get() && !target.get().player())) {
            return;
        }
        if (Targeting.angleTo(bridge, crystal.get()) > slack.get()) {
            if (rotation.is("None")) {
                return;
            }
            bridge.setRotation(Targeting.rotationTo(bridge, crystal.get()), rotation.is("Silent"));
        }
        lastHit = now;
        bridge.attack(crystal.get());
    }
}
