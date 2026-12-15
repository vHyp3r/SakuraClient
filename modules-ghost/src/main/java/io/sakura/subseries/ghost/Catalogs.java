package io.sakura.subseries.ghost;

import io.sakura.subseries.core.module.Module;

import java.util.List;

/** Every module of the Sakura Ghost build line. */
public final class Catalogs {
    private Catalogs() {
    }

    public static List<Module> all() {
        return List.of(
                new Hitboxes(),
                new AimAssist(),
                new AutoClicker(),
                new FastBridge(),
                new SafeWalk(),
                new WTap(),
                new DTap());
    }
}
