package io.sakura.subseries.ghost;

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

/** Pulls the aim toward a target a little at a time. Never snaps. */
@ModuleInfo(
        name = "AimAssist",
        subseries = SubSeries.GHOST,
        category = Category.COMBAT,
        risk = Risk.MEDIUM,
        description = "Slowly moves your aim toward the closest target. Speed and jitter are yours to set.")
public final class AimAssist extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", "Target search radius.", 4.5, 1, 8, 0.1));
    private final NumberSetting fov = add(new NumberSetting("Fov", "Only targets inside this cone.", 90, 10, 360, 5, "deg"));
    private final NumberSetting speed = add(new NumberSetting("Speed", "Degrees of rotation per tick.", 4.0, 0.2, 20, 0.2));
    private final NumberSetting jitter = add(new NumberSetting("Jitter", "Random wobble added to the step, in degrees.", 0.6, 0, 3, 0.1));
    private final BoolSetting silent = add(new BoolSetting("Silent", "Keep your own view still and send only the server rotation.", true));
    private final ModeSetting mode = add(new ModeSetting("Mode", "Pick the closest target, or the one you look at.",
            "Nearest", "Nearest", "Crosshair"));

    @Override
    public void tick(ModuleContext ctx) {
        var bridge = ctx.bridge();
        var target = mode.is("Crosshair")
                ? Targeting.best(bridge, range.get(), fov.get())
                : Targeting.closest(bridge, range.get());
        if (target.isEmpty()) {
            return;
        }
        double angle = Targeting.angleTo(bridge, target.get());
        if (angle > fov.get() / 2.0) {
            return;
        }
        var wanted = Targeting.rotationTo(bridge, target.get());
        float step = speed.asFloat();
        if (jitter.get() > 0) {
            step += (float) ((Math.random() * 2.0 - 1.0) * jitter.get());
        }
        // Slower when the crosshair is almost on target, so the pull fades out instead of fighting you.
        float scale = angle < 2.0 ? 0.25F : angle < 6.0 ? 0.6F : 1.0F;
        bridge.setRotation(bridge.rotation().stepTowards(wanted, Math.max(0.05F, step * scale)), silent.get());
    }
}
