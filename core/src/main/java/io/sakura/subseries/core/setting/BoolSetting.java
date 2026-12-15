package io.sakura.subseries.core.setting;

/** On or off. */
public final class BoolSetting extends Setting<Boolean> {

    public BoolSetting(String name, String description, boolean defaultValue) {
        super(name, description, defaultValue);
    }

    public boolean get() {
        return value();
    }

    @Override
    public String type() {
        return "boolean";
    }

    @Override
    public String asText() {
        return Boolean.toString(value());
    }

    @Override
    public void parse(String text) {
        String t = text == null ? "" : text.trim().toLowerCase();
        if (t.equals("true") || t.equals("on") || t.equals("yes") || t.equals("1")) {
            setValue(true);
        } else if (t.equals("false") || t.equals("off") || t.equals("no") || t.equals("0")) {
            setValue(false);
        }
    }
}
