package io.sakura.subseries.anarchy.java;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.ModeSetting;

/** Sends the ground flag while falling, so the server never starts a fall. */
@ModuleInfo(
        name = "NoFall",
        subseries = SubSeries.ANARCHY_JAVA,
        category = Category.MOVEMENT,
        risk = Risk.BLATANT,
        description = "Stops fall damage.")
public final class NoFall extends Module {
    private final ModeSetting mode = add(new ModeSetting("Mode", "Packet flag to send.",
            "OnGround", "OnGround", "GroundSpoof", "NoRotation"));

    @Override
    public void tick(ModuleContext ctx) {
        var bridge = ctx.bridge();
        if (bridge.onGround()) {
            return;
        }
        bridge.sendPacket("sakura:nofall", "mode=" + mode.get().toLowerCase());
    }
}
