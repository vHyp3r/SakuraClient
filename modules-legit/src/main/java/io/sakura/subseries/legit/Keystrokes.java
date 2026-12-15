package io.sakura.subseries.legit;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;

/** Draws the WASD keys and jumps. Shows what the player already does, nothing more. */
@ModuleInfo(
        name = "Keystrokes",
        subseries = SubSeries.LEGIT,
        category = Category.HUD,
        risk = Risk.NONE,
        description = "Shows the movement keys on screen.")
public final class Keystrokes extends Module {
    private static final int IDLE = 0x60101010;
    private static final int ACTIVE = 0x60FFFFFF;

    @Override
    public void render(ModuleContext ctx) {
        var hud = ctx.hud();
        boolean moving = ctx.bridge().moving();
        float x = 4;
        float y = hud.screenHeight() - 64;
        key(hud, "W", x + 18, y, moving ? ACTIVE : IDLE);
        key(hud, "A", x, y + 18, moving ? ACTIVE : IDLE);
        key(hud, "S", x + 18, y + 18, moving ? ACTIVE : IDLE);
        key(hud, "D", x + 36, y + 18, moving ? ACTIVE : IDLE);
    }

    private void key(io.sakura.subseries.core.platform.HudRenderer hud, String label, float x, float y, int color) {
        hud.rect(x, y, 16, 16, color);
        hud.outline(x, y, 16, 16, 1, 0xFF202020);
        hud.text(label, x + 5, y + 4, 1.0F, 0xFFFFFFFF);
    }
}
