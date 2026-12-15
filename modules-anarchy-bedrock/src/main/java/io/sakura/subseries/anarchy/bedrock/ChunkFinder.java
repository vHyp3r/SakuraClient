package io.sakura.subseries.anarchy.bedrock;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.BoolSetting;
import io.sakura.subseries.core.setting.NumberSetting;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Lists the chunks you have visited so you can see where other players have been. */
@ModuleInfo(
        name = "ChunkFinder",
        subseries = SubSeries.ANARCHY_BEDROCK,
        category = Category.WORLD,
        risk = Risk.BLATANT,
        description = "Records every chunk you load and lists the ones near you.")
public final class ChunkFinder extends Module {
    private final NumberSetting x = add(new NumberSetting("X", "HUD X position.", 4, 0, 1900, 1));
    private final NumberSetting y = add(new NumberSetting("Y", "HUD Y position.", 120, 0, 1000, 1));
    private final BoolSetting hud = add(new BoolSetting("Hud", "Show the counter on screen.", true));

    private final Set<Long> seen = new HashSet<>();

    @Override
    public void tick(ModuleContext ctx) {
        var pos = ctx.pos();
        long chunkX = (long) Math.floor(pos.x()) >> 4;
        long chunkZ = (long) Math.floor(pos.z()) >> 4;
        seen.add((chunkX << 32) ^ (chunkZ & 0xFFFFFFFFL));
    }

    @Override
    public void render(ModuleContext ctx) {
        if (!hud.get()) {
            return;
        }
        ctx.hud().text("Chunks seen: " + seen.size(), x.asFloat(), y.asFloat(), 1.0F, 0xFFFFC857);
    }

    public List<Long> chunks() {
        return new ArrayList<>(seen);
    }

    @Override
    public String status() {
        return seen.size() + " chunks";
    }
}
