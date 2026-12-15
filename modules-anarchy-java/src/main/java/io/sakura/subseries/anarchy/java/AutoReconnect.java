package io.sakura.subseries.anarchy.java;

import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.NumberSetting;

/** Rejoins the server after a disconnect. Useful in the 2b2t queue. */
@ModuleInfo(
        name = "AutoReconnect",
        subseries = SubSeries.ANARCHY_JAVA,
        category = Category.MISC,
        risk = Risk.BLATANT,
        description = "Reconnects after a disconnect, so the queue starts again on its own.")
public final class AutoReconnect extends Module {
    private final NumberSetting delay = add(new NumberSetting("Delay", "Seconds to wait before rejoining.", 3, 1, 60, 1, "s"));

    private long disconnectedAt;

    /** Called by the platform when the connection drops. */
    public void onDisconnect() {
        disconnectedAt = System.currentTimeMillis();
    }

    public boolean ready() {
        return enabled() && disconnectedAt > 0
                && System.currentTimeMillis() - disconnectedAt >= delay.get() * 1000;
    }

    public void reset() {
        disconnectedAt = 0;
    }

    @Override
    public String status() {
        return ready() ? "reconnecting" : "waiting";
    }
}
