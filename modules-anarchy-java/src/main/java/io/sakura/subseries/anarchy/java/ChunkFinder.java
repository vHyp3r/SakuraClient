package io.sakura.subseries.anarchy.java;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.BoolSetting;
import io.sakura.subseries.core.setting.NumberSetting;

import java.util.HashSet;
import java.util.Set;

/** Keeps a list of every chunk you loaded. */
@ModuleInfo(
        name = "ChunkFinder",
        subseries = SubSeries.ANARCHY_JAVA,
        category = Category.WORLD,
        risk = Risk.BLATANT,
        description = "Records the chunks you have visited and shows the count.")
public final class ChunkFinder extends Module {
    private final BoolSetting hud = add(new BoolSetting("Hud", "Show the counter.", true));
    private final NumberSetting x = add(new NumberSetting("X", "HUD X position.", 4, 0, 1900, 1));
    private final NumberSetting y = add(new NumberSetting("Y", "HUD Y position.", 140, 0, 1000, 1));

    private final Set<Long> visited = new HashSet<>();

    @Override
    public void tick(ModuleContext ctx) {
        var pos = ctx.pos();
        long cx = (long) Math.floor(pos.x()) >> 4;
        long cz = (long) Math.floor(pos.z()) >> 4;
        visited.add((cx << 32) ^ (cz & 0xFFFFFFFFL));
    }

    @Override
    public void render(ModuleContext ctx) {
        if (hud.get()) {
            ctx.hud().text("Chunks: " + visited.size(), x.asFloat(), y.asFloat(), 1.0F, 0xFFFFC857);
        }
    }

    public int count() {
        return visited.size();
    }
}
