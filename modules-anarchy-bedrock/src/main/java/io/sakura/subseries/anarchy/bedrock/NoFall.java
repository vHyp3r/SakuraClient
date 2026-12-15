package io.sakura.subseries.anarchy.bedrock;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.BoolSetting;
import io.sakura.subseries.core.setting.ModeSetting;

/** Stops fall damage. */
@ModuleInfo(
        name = "NoFall",
        subseries = SubSeries.ANARCHY_BEDROCK,
        category = Category.MOVEMENT,
        risk = Risk.BLATANT,
        description = "Removes fall damage.")
public final class NoFall extends Module {
    private final ModeSetting mode = add(new ModeSetting("Mode", "How the fall is cancelled.",
            "Packet", "Packet", "Water", "Jump"));
    private final BoolSetting onlyFalling = add(new BoolSetting("OnlyFalling", "Do nothing while you are on the ground.", true));

    private boolean falling;

    @Override
    public void tick(ModuleContext ctx) {
        var bridge = ctx.bridge();
        if (bridge.onGround()) {
            falling = false;
            return;
        }
        if (onlyFalling.get() && !falling) {
            // The platform marks a fall once the player drops more than three blocks.
            falling = true;
        }
        if (!falling) {
            return;
        }
        switch (mode.get()) {
            case "Water" -> bridge.useItem();
            case "Jump" -> bridge.swing();
            default -> bridge.sendPacket("sakura:nofall", "on_ground=true");
        }
    }
}
