package io.sakura.subseries.anarchy.bedrock;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.ModeSetting;
import io.sakura.subseries.core.setting.NumberSetting;

/** Walks through blocks. */
@ModuleInfo(
        name = "Phase",
        subseries = SubSeries.ANARCHY_BEDROCK,
        category = Category.MOVEMENT,
        risk = Risk.BLATANT,
        description = "Moves you through solid blocks.")
public final class Phase extends Module {
    private final ModeSetting mode = add(new ModeSetting("Mode", "How the block is passed.",
            "Pearl", "Pearl", "Packet", "Clip"));
    private final NumberSetting distance = add(new NumberSetting("Distance", "Blocks to move forward.", 1.0, 0.5, 5.0, 0.5));

    @Override
    public void tick(ModuleContext ctx) {
        var bridge = ctx.bridge();
        if (!bridge.moving()) {
            return;
        }
        switch (mode.get()) {
            case "Pearl" -> {
                if (bridge.count("minecraft:ender_pearl") > 0) {
                    bridge.useItem();
                }
            }
            case "Packet" -> bridge.sendPacket("sakura:phase", "distance=" + distance.asText());
            default -> bridge.sendPacket("sakura:clip", "distance=" + distance.asText());
        }
    }
}
