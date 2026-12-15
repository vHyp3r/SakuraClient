package io.sakura.subseries.core.setting;

/** A bounded number with a step size. */
public final class NumberSetting extends Setting<Double> {
    private final double min;
    private final double max;
    private final double step;
    private final String unit;

    public NumberSetting(String name, String description, double defaultValue, double min, double max, double step) {
        this(name, description, defaultValue, min, max, step, "");
    }

    public NumberSetting(String name, String description, double defaultValue,
                         double min, double max, double step, String unit) {
        super(name, description, defaultValue);
        this.min = min;
        this.max = max;
        this.step = step <= 0 ? 0.01 : step;
        this.unit = unit;
    }

    public double get() {
        return value();
    }

    public int asInt() {
        return (int) Math.round(value());
    }

    public long asLong() {
        return Math.round(value());
    }

    public float asFloat() {
        return value().floatValue();
    }

    public double min() {
        return min;
    }

    public double max() {
        return max;
    }

    public double step() {
        return step;
    }

    public String unit() {
        return unit;
    }

    /** Snaps to the nearest step inside the range. */
    public double snap(double raw) {
        double clamped = Math.max(min, Math.min(max, raw));
        double snapped = min + Math.round((clamped - min) / step) * step;
        return Math.max(min, Math.min(max, snapped));
    }

    @Override
    protected Double check(Double candidate) {
        return candidate == null ? defaultValue() : snap(candidate);
    }

    @Override
    public String type() {
        return "number";
    }

    @Override
    public String asText() {
        double v = value();
        if (step >= 1.0) {
            return Long.toString(Math.round(v));
        }
        return String.format(java.util.Locale.ROOT, "%.3f", v);
    }

    @Override
    public void parse(String text) {
        try {
            setValue(Double.parseDouble(text.trim()));
        } catch (NumberFormatException ignored) {
            // Keep the old value.
        }
    }
}
