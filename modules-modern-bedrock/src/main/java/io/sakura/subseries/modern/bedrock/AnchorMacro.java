package io.sakura.subseries.modern.bedrock;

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

/** Respawn anchor combo: place, charge with glowstone, then hit. */
@ModuleInfo(
        name = "AnchorMacro",
        subseries = SubSeries.MODERN_BEDROCK,
        category = Category.COMBAT,
        risk = Risk.HIGH,
        description = "Runs the anchor place, charge and detonate steps in order.",
        key = 66)
public final class AnchorMacro extends Module {
    private static final String ANCHOR = "minecraft:respawn_anchor";
    private static final String GLOWSTONE = "minecraft:glowstone";

    private final NumberSetting range = add(new NumberSetting("Range", "Target radius.", 4.0, 1, 6, 0.1));
    private final NumberSetting stepDelay = add(new NumberSetting("StepDelay", "Milliseconds between steps.", 90, 20, 500, 10, "ms"));
    private final BoolSetting autoCharge = add(new BoolSetting("AutoCharge", "Use glowstone before the hit.", true));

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
        switch (step % 3) {
            case 0 -> {
                int slot = bridge.findSlot(ANCHOR);
                if (slot >= 0) {
                    bridge.selectSlot(slot);
                    bridge.placeBlock(x, y, z, 1);
                }
            }
            case 1 -> {
                if (!autoCharge.get()) {
                    step++;
                    return;
                }
                int slot = bridge.findSlot(GLOWSTONE);
                if (slot >= 0) {
                    bridge.selectSlot(slot);
                    bridge.placeBlock(x, y, z, 1);
                }
            }
            default -> {
                int slot = bridge.findSlot(ANCHOR);
                if (slot >= 0) {
                    bridge.selectSlot(slot);
                    bridge.useItem();
                }
            }
        }
        step++;
    }

    @Override
    protected void onDisable() {
        step = 0;
    }
}
