package io.sakura.subseries.core;

/** The Minecraft edition a module runs on. */
public enum Target {
    JAVA("Java Edition"),
    BEDROCK("Bedrock Edition");

    private final String display;

    Target(String display) {
        this.display = display;
    }

    public String display() {
        return display;
    }
}
