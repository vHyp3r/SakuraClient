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

/** Respawn anchor combo for Java servers. */
@ModuleInfo(
        name = "AnchorMacro",
        subseries = SubSeries.MODERN_JAVA,
        category = Category.COMBAT,
        risk = Risk.HIGH,
        description = "Places, charges and detonates a respawn anchor.",
        key = 66)
public final class AnchorMacro extends Module {
    private static final String ANCHOR = "minecraft:respawn_anchor";
    private static final String GLOWSTONE = "minecraft:glowstone";

    private final NumberSetting range = add(new NumberSetting("Range", "Target radius.", 4.0, 1, 6, 0.1));
    private final NumberSetting stepDelay = add(new NumberSetting("StepDelay", "Milliseconds between steps.", 80, 20, 500, 10, "ms"));
    private final BoolSetting autoCharge = add(new BoolSetting("AutoCharge", "Charge before the hit.", true));
    private final NumberSetting charges = add(new NumberSetting("Charges", "Glowstone clicks before the hit.", 1, 1, 4, 1));

    private int step;
    private long lastStep;

    @Override
    public void tick(ModuleContext ctx) {
        long now = System.currentTimeMillis();
        if (!Timers.elapsed(now, lastStep, Math.round(stepDelay.get()))) {
            return;
        }
        var bridge = ctx.bridge();
        var target = Targeting.closest(bridge, range.get());
        if (target.isEmpty() || !target.get().player()) {
            step = 0;
            return;
        }
        var pos = target.get().position();
        int x = (int) Math.floor(pos.x());
        int y = (int) Math.floor(pos.y());
        int z = (int) Math.floor(pos.z());
        lastStep = now;
        int chargeSteps = autoCharge.get() ? charges.asInt() : 0;
        if (step == 0) {
            int slot = bridge.findSlot(ANCHOR);
            if (slot >= 0) {
                bridge.selectSlot(slot);
                bridge.placeBlock(x, y, z, 1);
            }
        } else if (step <= chargeSteps) {
            int slot = bridge.findSlot(GLOWSTONE);
            if (slot >= 0) {
                bridge.selectSlot(slot);
                bridge.placeBlock(x, y, z, 1);
            }
        } else {
            int slot = bridge.findSlot(ANCHOR);
            if (slot >= 0) {
                bridge.selectSlot(slot);
                bridge.useItem();
            }
        }
        step++;
        if (step > chargeSteps + 1) {
            step = 0;
        }
    }

    @Override
    protected void onDisable() {
        step = 0;
    }
}
