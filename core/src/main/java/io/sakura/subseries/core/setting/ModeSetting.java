package io.sakura.subseries.core.setting;

import java.util.List;

/** One of a fixed set of names. */
public final class ModeSetting extends Setting<String> {
    private final List<String> options;

    public ModeSetting(String name, String description, String defaultValue, String... options) {
        super(name, description, defaultValue);
        this.options = List.of(options);
        if (!this.options.contains(defaultValue)) {
            throw new IllegalArgumentException("Default " + defaultValue + " is not in " + this.options);
        }
    }

    public String get() {
        return value();
    }

    public List<String> options() {
        return options;
    }

    public boolean is(String option) {
        return value().equalsIgnoreCase(option);
    }

    /** Next option in the list, wrapping around. */
    public void cycle() {
        int i = options.indexOf(value());
        setValue(options.get((i + 1) % options.size()));
    }

    @Override
    protected String check(String candidate) {
        if (candidate == null) {
            return defaultValue();
        }
        for (String option : options) {
            if (option.equalsIgnoreCase(candidate)) {
                return option;
            }
        }
        return defaultValue();
    }

    @Override
    public String type() {
        return "mode";
    }

    @Override
    public String asText() {
        return value();
    }

    @Override
    public void parse(String text) {
        if (text != null) {
            setValue(text);
        }
    }
}
