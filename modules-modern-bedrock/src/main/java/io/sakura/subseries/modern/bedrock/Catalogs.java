package io.sakura.subseries.modern.bedrock;

import io.sakura.subseries.core.module.Module;

import java.util.List;

/** Bedrock combat modules for sword, crystal, mace and cart fights. */
public final class Catalogs {
    private Catalogs() {
    }

    public static List<Module> all() {
        return List.of(
                new AutoCrystal(),
                new AutoHitCrystal(),
                new AnchorMacro(),
                new AutoMace(),
                new LungeSwap(),
                new AutoCombo(),
                new TriggerBot(),
                new Reach(),
                new Hitboxes(),
                new AutoTotem(),
                new LegitInvTotem(),
                new KeyPearl(),
                new AutoBowBoost());
    }
}
