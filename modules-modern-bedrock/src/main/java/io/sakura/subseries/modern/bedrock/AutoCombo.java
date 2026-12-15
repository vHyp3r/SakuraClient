package io.sakura.subseries.modern.bedrock;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.AttackListener;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.BoolSetting;
import io.sakura.subseries.core.setting.NumberSetting;

/** Jumps between hits, which is how a player keeps the critical hit bonus. */
@ModuleInfo(
        name = "AutoCombo",
        subseries = SubSeries.MODERN_BEDROCK,
        category = Category.COMBAT,
        risk = Risk.HIGH,
        description = "Jumps on a rhythm so each hit lands as a critical.")
public final class AutoCombo extends Module implements AttackListener {
    private final NumberSetting delay = add(new NumberSetting("Delay", "Milliseconds after the hit before jumping.", 80, 0, 400, 10, "ms"));
    private final BoolSetting resetSprint = add(new BoolSetting("ResetSprint", "Drop sprint for the jump.", true));

    private long jumpAt = -1;

    @Override
    public void onAttack(ModuleContext ctx) {
        jumpAt = System.currentTimeMillis() + Math.round(delay.get());
    }

    @Override
    public void tick(ModuleContext ctx) {
        if (jumpAt < 0 || System.currentTimeMillis() < jumpAt) {
            return;
        }
        var bridge = ctx.bridge();
        if (!bridge.onGround()) {
            return;
        }
        if (resetSprint.get()) {
            bridge.setSprinting(false);
        }
        bridge.jump();
        jumpAt = -1;
    }

    @Override
    protected void onDisable() {
        jumpAt = -1;
    }
}
