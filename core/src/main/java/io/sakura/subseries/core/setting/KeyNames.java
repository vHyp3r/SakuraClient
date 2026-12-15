package io.sakura.subseries.core.setting;

import java.util.LinkedHashMap;
import java.util.Map;

/** Turns key codes into readable names for the GUI and for chat commands. */
public final class KeyNames {
    private static final Map<Integer, String> NAMED = new LinkedHashMap<>();

    static {
        NAMED.put(0, "None");
        NAMED.put(32, "Space");
        NAMED.put(39, "Apostrophe");
        NAMED.put(44, "Comma");
        NAMED.put(45, "Minus");
        NAMED.put(46, "Period");
        NAMED.put(47, "Slash");
        NAMED.put(59, "Semicolon");
        NAMED.put(61, "Equals");
        NAMED.put(91, "LeftBracket");
        NAMED.put(92, "Backslash");
        NAMED.put(93, "RightBracket");
        NAMED.put(96, "Grave");
        NAMED.put(256, "Escape");
        NAMED.put(257, "Enter");
        NAMED.put(258, "Tab");
        NAMED.put(259, "Backspace");
        NAMED.put(261, "Delete");
        NAMED.put(262, "Right");
        NAMED.put(263, "Left");
        NAMED.put(264, "Down");
        NAMED.put(265, "Up");
        NAMED.put(266, "PageUp");
        NAMED.put(267, "PageDown");
        NAMED.put(268, "Home");
        NAMED.put(269, "End");
        NAMED.put(280, "CapsLock");
        NAMED.put(290, "F1");
        NAMED.put(291, "F2");
        NAMED.put(292, "F3");
        NAMED.put(293, "F4");
        NAMED.put(294, "F5");
        NAMED.put(295, "F6");
        NAMED.put(296, "F7");
        NAMED.put(297, "F8");
        NAMED.put(298, "F9");
        NAMED.put(299, "F10");
        NAMED.put(300, "F11");
        NAMED.put(301, "F12");
        NAMED.put(340, "LeftShift");
        NAMED.put(341, "LeftControl");
        NAMED.put(342, "LeftAlt");
        NAMED.put(344, "RightShift");
        NAMED.put(345, "RightControl");
        NAMED.put(346, "RightAlt");
    }

    private KeyNames() {
    }

    public static String name(int key) {
        String named = NAMED.get(key);
        if (named != null) {
            return named;
        }
        if (key >= 65 && key <= 90) {
            return String.valueOf((char) key);
        }
        if (key >= 48 && key <= 57) {
            return String.valueOf((char) key);
        }
        if (key >= 320 && key <= 329) {
            return "Numpad" + (key - 320);
        }
        if (key >= 348 && key <= 359) {
            return "F" + (key - 287);
        }
        return "Key" + key;
    }

    /** Reads a key name back to a code. Returns 0 when the name is unknown. */
    public static int code(String name) {
        if (name == null) {
            return 0;
        }
        String wanted = name.trim();
        for (Map.Entry<Integer, String> e : NAMED.entrySet()) {
            if (e.getValue().equalsIgnoreCase(wanted)) {
                return e.getKey();
            }
        }
        try {
            return Integer.parseInt(wanted);
        } catch (NumberFormatException ignored) {
            // Fall through.
        }
        if (wanted.length() == 1) {
            char c = Character.toUpperCase(wanted.charAt(0));
            if ((c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9')) {
                return c;
            }
        }
        return 0;
    }
}
