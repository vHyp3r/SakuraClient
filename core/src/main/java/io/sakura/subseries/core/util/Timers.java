package io.sakura.subseries.core.util;

/** Small helpers for timers and random jitter. */
public final class Timers {
    private Timers() {
    }

    /** Milliseconds for one action at the given rate per second. */
    public static long intervalMs(double perSecond) {
        return Math.max(1L, Math.round(1000.0 / Math.max(0.01, perSecond)));
    }

    /** Value in [min, max] with a little randomness, so nothing is perfectly periodic. */
    public static long jittered(double perSecond, double jitterPercent) {
        double base = intervalMs(perSecond);
        double spread = base * Math.max(0.0, Math.min(0.9, jitterPercent / 100.0));
        return Math.round(base + (Math.random() * 2.0 - 1.0) * spread);
    }

    public static boolean elapsed(long nowMs, long lastMs, long intervalMs) {
        return nowMs - lastMs >= intervalMs;
    }
}
