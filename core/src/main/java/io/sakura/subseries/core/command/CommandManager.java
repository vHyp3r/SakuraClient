package io.sakura.subseries.core.command;

import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.config.ConfigManager;
import io.sakura.subseries.core.keybind.KeybindManager;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleManager;
import io.sakura.subseries.core.setting.KeyNames;
import io.sakura.subseries.core.setting.Setting;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/** Chat commands. Works in game and from a terminal, so the client is usable without a GUI. */
public final class CommandManager {
    public static final String PREFIX = ".";

    private final ModuleManager modules;
    private final KeybindManager keys;
    private final ConfigManager config;
    private Consumer<String> output = System.out::println;

    public CommandManager(ModuleManager modules, KeybindManager keys, ConfigManager config) {
        this.modules = modules;
        this.keys = keys;
        this.config = config;
    }

    public void setOutput(Consumer<String> output) {
        this.output = output;
    }

    /** Handles a chat line. Returns true when the line was a client command. */
    public boolean handle(String line) {
        if (line == null || !line.startsWith(PREFIX)) {
            return false;
        }
        List<String> out = run(line.substring(PREFIX.length()));
        out.forEach(output);
        return true;
    }

    public List<String> run(String line) {
        List<String> out = new ArrayList<>();
        String[] args = line.trim().split("\\s+");
        if (args.length == 0 || args[0].isEmpty()) {
            out.add("Type " + PREFIX + "help for the command list.");
            return out;
        }
        String command = args[0].toLowerCase();
        switch (command) {
            case "help" -> {
                out.add(PREFIX + "subseries                  list the six build lines");
                out.add(PREFIX + "modules [subseries]        list modules");
                out.add(PREFIX + "toggle <module>            turn a module on or off");
                out.add(PREFIX + "on|off <module>            set a module state");
                out.add(PREFIX + "set <module> <setting> <v> change a setting");
                out.add(PREFIX + "bind <module> <key>        set a keybind");
                out.add(PREFIX + "status                     show active modules");
                out.add(PREFIX + "save|reload                write or read the config");
            }
            case "subseries", "sub" -> {
                for (SubSeries sub : SubSeries.values()) {
                    out.add(sub.display() + " [" + sub.ceiling() + "] on " + sub.targets()
                            + " for " + String.join(", ", sub.servers()));
                }
            }
            case "modules", "list" -> {
                List<Module> list = args.length > 1
                        ? modules.of(parseSub(args[1]).orElse(SubSeries.LEGIT))
                        : modules.loaded();
                if (list.isEmpty()) {
                    out.add("No modules.");
                }
                for (Module m : list) {
                    out.add((m.enabled() ? "[x] " : "[ ] ") + m.subseries().name() + "/" + m.name()
                            + " (" + m.category() + ", " + m.risk() + ")");
                }
            }
            case "toggle", "t" -> optionalModule(args, out).ifPresent(Module::toggle);
            case "on" -> optionalModule(args, out).ifPresent(m -> m.setEnabled(true));
            case "off" -> optionalModule(args, out).ifPresent(m -> m.setEnabled(false));
            case "set" -> {
                if (args.length < 4) {
                    out.add("Use " + PREFIX + "set <module> <setting> <value>");
                    return out;
                }
                Optional<Module> module = modules.find(args[1]);
                if (module.isEmpty()) {
                    out.add("No module called " + args[1]);
                    return out;
                }
                Setting<?> setting = module.get().setting(args[2]);
                if (setting == null) {
                    out.add("No setting " + args[2] + " on " + module.get().name());
                    return out;
                }
                String value = line.trim().substring(line.trim().indexOf(args[3]));
                setting.parse(value);
                out.add(module.get().name() + " " + setting.name() + " = " + setting.asText());
            }
            case "bind" -> {
                if (args.length < 3) {
                    out.add("Use " + PREFIX + "bind <module> <key>");
                    return out;
                }
                Optional<Module> module = modules.find(args[1]);
                if (module.isEmpty()) {
                    out.add("No module called " + args[1]);
                    return out;
                }
                int key = KeyNames.code(args[2]);
                keys.bind(module.get(), key);
                out.add(module.get().name() + " bound to " + KeyNames.name(key));
            }
            case "status" -> {
                List<Module> active = modules.enabled();
                out.add(active.size() + " modules on for " + modules.activeTarget().display());
                active.forEach(m -> out.add(" - " + m.subseries().name() + "/" + m.name()));
            }
            case "save" -> {
                config.save();
                out.add("Saved " + config.path());
            }
            case "reload", "load" -> out.add(config.load() ? "Config loaded" : "No config file yet");
            case "offall", "panic" -> {
                modules.disableAll();
                out.add("All modules off");
            }
            default -> out.add("Unknown command " + command);
        }
        return out;
    }

    private Optional<Module> optionalModule(String[] args, List<String> out) {
        if (args.length < 2) {
            out.add("Name a module.");
            return Optional.empty();
        }
        Optional<Module> module = modules.find(args[1]);
        if (module.isEmpty()) {
            out.add("No module called " + args[1] + ". Try " + PREFIX + "modules.");
        }
        return module;
    }

    private Optional<SubSeries> parseSub(String name) {
        for (SubSeries sub : SubSeries.values()) {
            if (sub.name().equalsIgnoreCase(name) || sub.display().toLowerCase().contains(name.toLowerCase())) {
                return Optional.of(sub);
            }
        }
        return Optional.empty();
    }
}
