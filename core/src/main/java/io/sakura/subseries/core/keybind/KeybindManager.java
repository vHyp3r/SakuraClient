package io.sakura.subseries.core.keybind;

import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleManager;
import io.sakura.subseries.core.setting.KeyNames;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Maps key codes to modules. A module keeps its own default key from {@code @ModuleInfo}. */
public final class KeybindManager {
    private final ModuleManager modules;
    private final Map<Integer, String> bindings = new LinkedHashMap<>();

    public KeybindManager(ModuleManager modules) {
        this.modules = modules;
        reloadDefaults();
    }

    /** Rebuilds the table from module metadata and config overrides. */
    public void reloadDefaults() {
        bindings.clear();
        for (Module module : modules.all()) {
            if (module.defaultKey() != 0) {
                bindings.put(module.defaultKey(), keyOf(module));
            }
        }
    }

    public static String keyOf(Module module) {
        return module.subseries().name() + "/" + module.name();
    }

    public void bind(Module module, int key) {
        bindings.entrySet().removeIf(e -> e.getValue().equals(keyOf(module)));
        if (key != 0) {
            bindings.put(key, keyOf(module));
        }
    }

    public Optional<Module> moduleFor(int key) {
        String id = bindings.get(key);
        if (id == null) {
            return Optional.empty();
        }
        String[] parts = id.split("/", 2);
        return modules.find(SubSeries.valueOf(parts[0]), parts[1]);
    }

    public Map<Integer, String> bindings() {
        return Map.copyOf(bindings);
    }

    public String describe() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Integer, String> e : bindings.entrySet()) {
            sb.append(KeyNames.name(e.getKey())).append(" -> ").append(e.getValue()).append('\n');
        }
        return sb.isEmpty() ? "no bindings" : sb.toString().trim();
    }

    /** Handles a key press. Returns true when a module was toggled. */
    public boolean press(int key) {
        Optional<Module> module = moduleFor(key);
        if (module.isPresent()) {
            Module m = module.get();
            m.toggle();
            return true;
        }
        return false;
    }
}
