package io.sakura.subseries.core.module;

/** How far a module goes past a fair fight. Used to keep subseries honest. */
public enum Risk {
    /** Cosmetic or information only. No advantage. */
    NONE,
    /** Small, human-looking help. Ghost class. */
    LOW,
    /** Clear advantage but made to look like a player. */
    MEDIUM,
    /** Obvious cheat that staff can see. */
    HIGH,
    /** Anarchy only. Nothing is hidden. */
    BLATANT;

    public boolean atMost(Risk ceiling) {
        return ordinal() <= ceiling.ordinal();
    }
}
