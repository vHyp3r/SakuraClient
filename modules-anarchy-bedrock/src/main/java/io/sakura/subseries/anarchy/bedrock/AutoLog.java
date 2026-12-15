package io.sakura.subseries.anarchy.bedrock;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.BoolSetting;
import io.sakura.subseries.core.setting.NumberSetting;
import io.sakura.subseries.core.util.Targeting;

/** Leaves the server before a player can kill you. */
@ModuleInfo(
        name = "AutoLog",
        subseries = SubSeries.ANARCHY_BEDROCK,
        category = Category.MISC,
        risk = Risk.BLATANT,
        description = "Disconnects when a player is close and your health is low.")
public final class AutoLog extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", "Player detection radius.", 8, 2, 32, 1));
    private final NumberSetting health = add(new NumberSetting("Health", "Disconnect below this health, in hearts.", 8, 1, 20, 0.5));
    private final BoolSetting announce = add(new BoolSetting("Announce", "Say a message before leaving.", true));

    private boolean fired;

    @Override
    public void tick(ModuleContext ctx) {
        if (fired) {
            return;
        }
        var bridge = ctx.bridge();
        var near = Targeting.closest(bridge, range.get());
        if (near.isEmpty() || !near.get().player()) {
            return;
        }
        if (bridge.health() > health.get()) {
            return;
        }
        fired = true;
        if (announce.get()) {
            bridge.sendChat("logging");
        }
        bridge.disconnect();
    }

    @Override
    protected void onDisable() {
        fired = false;
    }
}
