package io.sakura.subseries.ghost;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.NumberSetting;

/** Sneaks only when the block in front of your feet is missing, so you bridge without slowing down. */
@ModuleInfo(
        name = "FastBridge",
        subseries = SubSeries.GHOST,
        category = Category.MOVEMENT,
        risk = Risk.MEDIUM,
        description = "Sneaks at the edge and unsneaks on solid ground."
)
public final class FastBridge extends Module {
    private final NumberSetting ahead = add(new NumberSetting("Ahead", "How far in front to test, in blocks.", 0.3, 0.15, 0.6, 0.05));
    private final NumberSetting releaseDelay = add(new NumberSetting("ReleaseDelay", "Ticks to wait before standing up.", 1, 0, 5, 1, "t"));

    private long releasedAt = -1;

    @Override
    protected void onDisable() {
        releasedAt = -1;
    }

    @Override
    public void tick(ModuleContext ctx) {
        var bridge = ctx.bridge();
        if (!bridge.moving()) {
            if (bridge.sneaking() && releasedAt < 0) {
                releasedAt = ctx.tick();
            }
            if (releasedAt >= 0 && ctx.tick() - releasedAt >= releaseDelay.asLong()) {
                bridge.setSneaking(false);
                releasedAt = -1;
            }
            return;
        }
        boolean safe = bridge.hasSupport(ahead.get(), 0) && bridge.hasSupport(ahead.get(), 0.3);
        releasedAt = -1;
        bridge.setSneaking(!safe);
    }
}
