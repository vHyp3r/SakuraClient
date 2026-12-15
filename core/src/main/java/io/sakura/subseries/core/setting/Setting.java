package io.sakura.subseries.core.setting;

/** One tunable value of a module. Values are stored as text so config stays readable. */
public abstract class Setting<T> {
    private final String name;
    private final String description;
    private final T defaultValue;
    private T value;

    protected Setting(String name, String description, T defaultValue) {
        this.name = name;
        this.description = description;
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }

    public final String name() {
        return name;
    }

    public final String description() {
        return description;
    }

    public final T defaultValue() {
        return defaultValue;
    }

    public final T value() {
        return value;
    }

    public final void setValue(T newValue) {
        this.value = check(newValue);
    }

    /** Rejects values this setting cannot hold. */
    protected T check(T candidate) {
        return candidate;
    }

    public final void reset() {
        this.value = defaultValue;
    }

    public abstract String type();

    /** Current value as text. */
    public abstract String asText();

    /** Sets the value from text. Bad text is ignored and leaves the old value in place. */
    public void parse(String text) {
        // Subclasses override.
    }

    @Override
    public String toString() {
        return name + "=" + asText();
    }
}
