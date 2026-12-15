package io.sakura.subseries.core;

import io.sakura.subseries.core.module.Risk;

import java.util.List;

/**
 * One build line of the client. Each SubSeries owns its own module tree and its own
 * risk ceiling, so a Legit build can never load a blatant module by accident.
 */
public enum SubSeries {
    LEGIT(
            "Sakura Legit",
            Risk.NONE,
            List.of(Target.JAVA, Target.BEDROCK),
            List.of("any server"),
            "Only cosmetic and information modules. No unfair advantage."),
    GHOST(
            "Sakura Ghost",
            Risk.MEDIUM,
            List.of(Target.JAVA, Target.BEDROCK),
            List.of("any server"),
            "Silent help that stays inside what a good player can do."),
    ANARCHY_BEDROCK(
            "Sakura BlatantAnarchy Bedrock",
            Risk.BLATANT,
            List.of(Target.BEDROCK),
            List.of("2b2tpe.org", "2b2tmcpe.org", "cpe.ign.gg"),
            "No-hiding anarchy tools for Bedrock anarchy servers."),
    ANARCHY_JAVA(
            "Sakura BlatantAnarchy Java",
            Risk.BLATANT,
            List.of(Target.JAVA),
            List.of("2b2t.org", "constantiam.net"),
            "No-hiding anarchy tools for Java anarchy servers."),
    MODERN_BEDROCK(
            "Sakura BedrockModern",
            Risk.HIGH,
            List.of(Target.BEDROCK),
            List.of("cpe.ign.gg", "2b2tpe.org", "practice servers"),
            "Sword, crystal, mace and cart combat for Bedrock."),
    MODERN_JAVA(
            "Sakura JavaModern",
            Risk.HIGH,
            List.of(Target.JAVA),
            List.of("practice servers", "crystal PvP servers"),
            "Sword, crystal, mace and cart combat for Java.");

    private final String display;
    private final Risk ceiling;
    private final List<Target> targets;
    private final List<String> servers;
    private final String summary;

    SubSeries(String display, Risk ceiling, List<Target> targets, List<String> servers, String summary) {
        this.display = display;
        this.ceiling = ceiling;
        this.targets = List.copyOf(targets);
        this.servers = List.copyOf(servers);
        this.summary = summary;
    }

    public String display() {
        return display;
    }

    public Risk ceiling() {
        return ceiling;
    }

    public List<Target> targets() {
        return targets;
    }

    public List<String> servers() {
        return servers;
    }

    public String summary() {
        return summary;
    }

    public boolean supports(Target target) {
        return targets.contains(target);
    }

    /** False when a module goes further than this build line allows. */
    public boolean allows(Risk risk) {
        return risk.atMost(ceiling);
    }

    public static List<SubSeries> forTarget(Target target) {
        return java.util.Arrays.stream(values()).filter(s -> s.supports(target)).toList();
    }
}
