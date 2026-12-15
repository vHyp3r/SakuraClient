package io.sakura.subseries.modern.java;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Category;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleInfo;
import io.sakura.subseries.core.module.Risk;
import io.sakura.subseries.core.setting.BoolSetting;
import io.sakura.subseries.core.setting.ModeSetting;
import io.sakura.subseries.core.setting.NumberSetting;
import io.sakura.subseries.core.util.Targeting;
import io.sakura.subseries.core.util.Timers;

/** Places and breaks end crystals near a target. */
@ModuleInfo(
        name = "AutoCrystal",
        subseries = SubSeries.MODERN_JAVA,
        category = Category.COMBAT,
        risk = Risk.HIGH,
        description = "Places crystals beside a target and detonates them.",
        key = 71)
public final class AutoCrystal extends Module {
    private static final String CRYSTAL = "minecraft:end_crystal";
    private static final String OBSIDIAN = "minecraft:obsidian";

    private final NumberSetting placeRange = add(new NumberSetting("PlaceRange", "How far a crystal can be placed.", 4.5, 1, 6, 0.1));
    private final NumberSetting breakRange = add(new NumberSetting("BreakRange", "How far a crystal can be hit.", 4.5, 1, 6, 0.1));
    private final NumberSetting delay = add(new NumberSetting("Delay", "Milliseconds between actions.", 90, 0, 1000, 10, "ms"));
    private final ModeSetting rotation = add(new ModeSetting("Rotation", "How the aim is handled.",
            "Silent", "Silent", "Client", "None"));
    private final BoolSetting place = add(new BoolSetting("Place", "Place crystals as well as break them.", true));
    private final BoolSetting sequential = add(new BoolSetting("Sequential", "Break, then place, then break again.", true));

    private long lastAction;

    @Override
    public void tick(ModuleContext ctx) {
        long now = System.currentTimeMillis();
        if (!Timers.elapsed(now, lastAction, Math.round(delay.get()))) {
            return;
        }
        var bridge = ctx.bridge();
        var target = Targeting.closest(bridge, placeRange.get() + 1.5);
        if (target.isEmpty() || !target.get().player()) {
            return;
        }
        var crystals = bridge.entities(breakRange.get()).stream()
                .filter(e -> e.name().toLowerCase().contains("end_crystal"))
                .toList();
        if (!crystals.isEmpty()) {
            lastAction = now;
            if (!rotation.is("None")) {
                bridge.setRotation(Targeting.rotationTo(bridge, crystals.get(0)), rotation.is("Silent"));
            }
            bridge.attack(crystals.get(0));
            return;
        }
        if (!place.get() || bridge.count(CRYSTAL) == 0) {
            return;
        }
        var pos = target.get().position();
        int x = (int) Math.floor(pos.x());
        int y = (int) Math.floor(pos.y()) - 1;
        int z = (int) Math.floor(pos.z());
        lastAction = now;
        if (bridge.count(OBSIDIAN) > 0) {
            bridge.placeBlock(x, y, z, 1);
        }
        int slot = bridge.findSlot(CRYSTAL);
        if (slot >= 0) {
            bridge.selectSlot(slot);
            bridge.placeBlock(x, y + 1, z, 1);
        }
        if (sequential.get()) {
            // Next tick breaks the crystal that was just placed.
            lastAction = now;
        }
    }
}
