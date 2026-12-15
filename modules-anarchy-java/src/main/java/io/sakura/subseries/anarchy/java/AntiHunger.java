package io.sakura.subseries.anarchy.java;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.BoolSetting;

/** Stops the sprint and jump packets that use up hunger. */
@ModuleInfo(
        name = "AntiHunger",
        subseries = SubSeries.ANARCHY_JAVA,
        category = Category.PLAYER,
        risk = Risk.BLATANT,
        description = "Reduces how fast your hunger drains while you travel.")
public final class AntiHunger extends Module {
    private final BoolSetting sprint = add(new BoolSetting("Sprint", "Hide the sprint flag on the server side.", true));
    private final BoolSetting jump = add(new BoolSetting("Jump", "Hide the jump flag.", true));

    @Override
    public void tick(ModuleContext ctx) {
        var bridge = ctx.bridge();
        if (sprint.get() && bridge.sprinting()) {
            bridge.sendPacket("sakura:hunger", "sprint=false");
        }
        if (jump.get() && !bridge.onGround()) {
            bridge.sendPacket("sakura:hunger", "on_ground=true");
        }
    }
}
