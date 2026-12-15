package io.sakura.subseries.anarchy.bedrock;

import io.sakura.subseries.core.module.Module;

import java.util.List;

/** Blatant anarchy modules for Bedrock servers such as 2b2tpe.org and cpe.ign.gg. */
public final class Catalogs {
    private Catalogs() {
    }

    public static List<Module> all() {
        return List.of(
                new KillAura(),
                new Surround(),
                new AutoTrap(),
                new HoleFiller(),
                new Scaffold(),
                new NoFall(),
                new AntiVoid(),
                new AutoLog(),
                new ChunkFinder(),
                new Speed(),
                new Timer(),
                new Phase());
    }
}
