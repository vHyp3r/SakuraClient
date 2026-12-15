package io.sakura.subseries.core.module;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.setting.Setting;

import java.util.ArrayList;
import java.util.List;

/** Base class for every module. Subclasses declare {@link ModuleInfo} and add settings. */
public abstract class Module {
    private final ModuleInfo info;
    private final List<Setting<?>> settings = new ArrayList<>();
    private ModuleManager manager;
    private boolean enabled;

    protected Module() {
        this.info = getClass().getAnnotation(ModuleInfo.class);
        if (info == null) {
            throw new IllegalStateException(getClass().getName() + " has no @ModuleInfo");
        }
    }

    public final ModuleInfo info() {
        return info;
    }

    public final String name() {
        return info.name();
    }

    public final SubSeries subseries() {
        return info.subseries();
    }

    public final Category category() {
        return info.category();
    }

    public final Risk risk() {
        return info.risk();
    }

    public final String description() {
        return info.description();
    }

    public final int defaultKey() {
        return info.key();
    }

    public final List<Setting<?>> settings() {
        return List.copyOf(settings);
    }

    public final <S extends Setting<?>> S add(S setting) {
        settings.add(setting);
        return setting;
    }

    public final Setting<?> setting(String name) {
        for (Setting<?> s : settings) {
            if (s.name().equalsIgnoreCase(name)) {
                return s;
            }
        }
        return null;
    }

    final void attach(ModuleManager manager) {
        this.manager = manager;
    }

    protected final ModuleManager manager() {
        return manager;
    }

    public final boolean enabled() {
        return enabled;
    }

    public final void setEnabled(boolean value) {
        if (enabled == value) {
            return;
        }
        enabled = value;
        try {
            if (value) {
                onEnable();
            } else {
                onDisable();
            }
        } catch (RuntimeException e) {
            enabled = false;
            throw e;
        }
        if (manager != null) {
            manager.onToggled(this);
        }
    }

    public final void toggle() {
        setEnabled(!enabled);
    }

    /** Short state line for the HUD and the module list. */
    public String status() {
        return enabled ? "on" : "off";
    }

    protected void onEnable() {
    }

    protected void onDisable() {
    }

    /** Called once per client tick while enabled. */
    public void tick(ModuleContext ctx) {
    }

    /** Called once per frame while enabled, for HUD and world drawing. */
    public void render(ModuleContext ctx) {
    }

    @Override
    public String toString() {
        return subseries().display() + "/" + name();
    }
}
