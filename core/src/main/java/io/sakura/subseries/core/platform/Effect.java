package io.sakura.subseries.core.platform;

/** A status effect on the player, as HUD modules need it. */
public record Effect(String id, int amplifier, int secondsLeft) {

    /** Example: "Speed II 1:20". */
    public String display() {
        String roman = switch (amplifier) {
            case 0 -> "I";
            case 1 -> "II";
            case 2 -> "III";
            case 3 -> "IV";
            default -> "V" + Math.max(0, amplifier - 4);
        };
        String shortId = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
        String pretty = shortId.replace('_', ' ');
        return pretty.substring(0, 1).toUpperCase() + pretty.substring(1) + " " + roman
                + " " + (secondsLeft / 60) + ":" + String.format("%02d", secondsLeft % 60);
    }
}
