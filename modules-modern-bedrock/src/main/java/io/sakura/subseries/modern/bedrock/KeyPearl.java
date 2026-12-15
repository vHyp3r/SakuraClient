package io.sakura.subseries.modern.bedrock;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.BoolSetting;
import io.sakura.subseries.core.setting.NumberSetting;

/** Throws a pearl the moment you press the key. Nothing else runs. */
@ModuleInfo(
        name = "KeyPearl",
        subseries = SubSeries.MODERN_BEDROCK,
        category = Category.PLAYER,
        risk = Risk.HIGH,
        description = "Throws an ender pearl when you press its key.",
        key = 82)
public final class KeyPearl extends Module {
    private static final String PEARL = "minecraft:ender_pearl";

    private final NumberSetting delay = add(new NumberSetting("Delay", "Milliseconds before the throw.", 0, 0, 300, 10, "ms"));
    private final BoolSetting switchBack = add(new BoolSetting("SwitchBack", "Return to your old hotbar slot after the throw.", true));

    private int previousSlot = -1;
    private long throwAt = -1;

    @Override
    protected void onEnable() {
        throwAt = System.currentTimeMillis() + Math.round(delay.get());
    }

    @Override
    public void tick(ModuleContext ctx) {
        if (throwAt < 0 || System.currentTimeMillis() < throwAt) {
            return;
        }
        var bridge = ctx.bridge();
        int slot = bridge.findSlot(PEARL);
        if (slot < 0) {
            bridge.notify("KeyPearl: no ender pearl");
            setEnabled(false);
            return;
        }
        previousSlot = bridge.selectedSlot();
        bridge.selectSlot(slot);
        bridge.useItem();
        if (switchBack.get() && previousSlot >= 0) {
            bridge.selectSlot(previousSlot);
        }
        throwAt = -1;
        setEnabled(false);
    }

    @Override
    protected void onDisable() {
        throwAt = -1;
    }
}
