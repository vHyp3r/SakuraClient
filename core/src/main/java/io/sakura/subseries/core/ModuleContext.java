package io.sakura.subseries.core;

import io.sakura.subseries.core.module.ModuleManager;
import io.sakura.subseries.core.platform.ClientBridge;
import io.sakura.subseries.core.platform.HudRenderer;
import io.sakura.subseries.core.platform.Rotation;
import io.sakura.subseries.core.platform.Vec3;

/** What a module gets on every tick: the bridge, the module list and a tick counter. */
public final class ModuleContext {
    private final ClientBridge bridge;
    private final ModuleManager modules;
    private long tick;

    public ModuleContext(ClientBridge bridge, ModuleManager modules) {
        this.bridge = bridge;
        this.modules = modules;
    }

    public ClientBridge bridge() {
        return bridge;
    }

    public ModuleManager modules() {
        return modules;
    }

    public long tick() {
        return tick;
    }

    public void advanceTick() {
        tick++;
    }

    public HudRenderer hud() {
        return bridge.hud();
    }

    public Vec3 pos() {
        return bridge.position();
    }

    public Rotation rotation() {
        return bridge.rotation();
    }

    public boolean isOn(SubSeries subseries, String moduleName) {
        return modules.find(subseries, moduleName).map(m -> m.enabled()).orElse(false);
    }
}
