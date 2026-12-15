package io.sakura.subseries.core.setting;

/** A single key code, GLFW style. 0 means unbound. */
public final class KeySetting extends Setting<Integer> {

    public KeySetting(String name, String description, int defaultKey) {
        super(name, description, defaultKey);
    }

    public int get() {
        return value();
    }

    public boolean bound() {
        return value() != 0;
    }

    public String keyName() {
        return KeyNames.name(value());
    }

    @Override
    protected Integer check(Integer candidate) {
        return candidate == null ? 0 : Math.max(0, candidate);
    }

    @Override
    public String type() {
        return "key";
    }

    @Override
    public String asText() {
        return Integer.toString(value());
    }

    @Override
    public void parse(String text) {
        try {
            setValue(Integer.parseInt(text.trim()));
        } catch (NumberFormatException ignored) {
            // Keep the old value.
        }
    }
}
