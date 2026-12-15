package io.sakura.subseries.core.module;

import io.sakura.subseries.core.ModuleContext;

/** Implemented by modules that react to an attack the player sends. WTap and AutoCombo use it. */
public interface AttackListener {
    void onAttack(ModuleContext ctx);
}
