package io.sakura.subseries.legit;

import io.sakura.subseries.core.module.Module;

import java.util.List;

/** Every module of the Sakura Legit build line. No module here gives an unfair advantage. */
public final class Catalogs {
    private Catalogs() {
    }

    public static List<Module> all() {
        return List.of(
                new ToggleSprint(),
                new FpsDisplay(),
                new Coordinates(),
                new Keystrokes(),
                new ArmorHud(),
                new PotionTimers(),
                new Zoom(),
                new ComboCounter());
    }
}
