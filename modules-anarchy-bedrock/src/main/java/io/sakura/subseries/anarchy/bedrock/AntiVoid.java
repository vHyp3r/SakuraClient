package io.sakura.subseries.anarchy.bedrock;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.BoolSetting;
import io.sakura.subseries.core.setting.NumberSetting;

/** Catches you when you fall below a height you set. */
@ModuleInfo(
        name = "AntiVoid",
        subseries = SubSeries.ANARCHY_BEDROCK,
        category = Category.MOVEMENT,
        risk = Risk.BLATANT,
        description = "Places a block under you when you fall below the set height.")
public final class AntiVoid extends Module {
    private static final String BLOCK = "minecraft:obsidian";

    private final NumberSetting height = add(new NumberSetting("Height", "Block below this Y is caught.", 0, -64, 64, 1));
    private final BoolSetting needBlock = add(new BoolSetting("NeedBlock", "Only act when you carry the block.", true));

    @Override
    public void tick(ModuleContext ctx) {
        var bridge = ctx.bridge();
        var pos = bridge.position();
        if (pos.y() > height.get()) {
            return;
        }
        if (needBlock.get() && bridge.count(BLOCK) == 0) {
            bridge.notify("AntiVoid: no " + BLOCK + " in the hotbar");
            return;
        }
        bridge.placeBlock((int) Math.floor(pos.x()), (int) Math.floor(pos.y()) - 1, (int) Math.floor(pos.z()), 1);
    }
}
