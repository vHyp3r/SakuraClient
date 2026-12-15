package io.sakura.subseries.anarchy.java;

import io.sakura.subseries.core.module.Module;

import java.util.List;

/** Blatant anarchy modules for Java servers such as 2b2t.org and constantiam.net. */
public final class Catalogs {
    private Catalogs() {
    }

    public static List<Module> all() {
        return List.of(
                new KillAura(),
                new Surround(),
                new AutoTrap(),
                new HoleFiller(),
                new AutoCity(),
                new Scaffold(),
                new NoFall(),
                new AntiHunger(),
                new ChunkFinder(),
                new AutoReconnect(),
                new Speed(),
                new Timer());
    }
}
