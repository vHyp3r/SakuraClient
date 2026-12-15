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

/** Swings the mace when you fall onto a target for the extra smash damage. */
@ModuleInfo(
        name = "AutoMace",
        subseries = SubSeries.MODERN_BEDROCK,
        category = Category.COMBAT,
        risk = Risk.HIGH,
        description = "Attacks with the mace while falling.")
public final class AutoMace extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", "Attack radius.", 4.0, 1, 6, 0.1));
    private final NumberSetting delay = add(new NumberSetting("Delay", "Milliseconds between swings.", 150, 50, 1000, 10, "ms"));
    private final BoolSetting needFall = add(new BoolSetting("NeedFall", "Only hit while falling.", true));

    private long lastSwing;

    @Override
    public void tick(ModuleContext ctx) {
        long now = System.currentTimeMillis();
        if (!Timers.elapsed(now, lastSwing, Math.round(delay.get()))) {
            return;
        }
        var bridge = ctx.bridge();
        if (needFall.get() && bridge.onGround()) {
            return;
        }
        int mace = -1;
        for (String id : new String[]{"minecraft:mace"}) {
            mace = bridge.findSlot(id);
        }
        if (mace < 0) {
            return;
        }
        var target = Targeting.closest(bridge, range.get());
        if (target.isEmpty() || !target.get().player()) {
            return;
        }
        lastSwing = now;
        bridge.selectSlot(mace);
        bridge.setRotation(Targeting.rotationTo(bridge, target.get()), true);
        bridge.attack(target.get());
    }
}
