package io.sakura.subseries.core.module;

import io.sakura.subseries.core.ModuleContext;
import io.sakura.subseries.core.SubSeries;
import io.sakura.subseries.core.Target;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/** Holds every module of every subseries. Enforces target and risk rules at register time. */
public final class ModuleManager {
    private final List<Module> modules = new ArrayList<>();
    private final List<java.util.function.Consumer<Module>> toggleListeners = new ArrayList<>();
    private Target activeTarget = Target.JAVA;

    public void setActiveTarget(Target target) {
        this.activeTarget = target;
    }

    public Target activeTarget() {
        return activeTarget;
    }

    public void register(Module module) {
        SubSeries sub = module.subseries();
        if (!sub.allows(module.risk())) {
            throw new IllegalArgumentException(module + " has risk " + module.risk()
                    + " but " + sub.display() + " allows at most " + sub.ceiling());
        }
        if (find(module.subseries(), module.name()).isPresent()) {
            throw new IllegalStateException("Duplicate module " + module);
        }
        module.attach(this);
        modules.add(module);
    }

    public void register(Supplier<? extends Module> supplier) {
        register(supplier.get());
    }

    public void onToggled(Module module) {
        for (java.util.function.Consumer<Module> listener : List.copyOf(toggleListeners)) {
            listener.accept(module);
        }
    }

    public void addToggleListener(java.util.function.Consumer<Module> listener) {
        toggleListeners.add(listener);
    }

    public List<Module> all() {
        return List.copyOf(modules);
    }

    public List<Module> of(SubSeries subseries) {
        return modules.stream()
                .filter(m -> m.subseries() == subseries)
                .sorted(Comparator.comparing((Module m) -> m.category().ordinal()).thenComparing(Module::name))
                .toList();
    }

    public List<Module> loaded() {
        return modules.stream()
                .filter(m -> m.subseries().supports(activeTarget))
                .sorted(Comparator.comparing((Module m) -> m.subseries().ordinal()).thenComparing(Module::name))
                .toList();
    }

    public List<Module> enabled() {
        return loaded().stream().filter(Module::enabled).toList();
    }

    public Optional<Module> find(SubSeries subseries, String name) {
        return modules.stream()
                .filter(m -> m.subseries() == subseries && m.name().equalsIgnoreCase(name))
                .findFirst();
    }

    /** Finds a loaded module by name, or by "subseries/module". */
    public Optional<Module> find(String query) {
        String[] parts = query.split("[/:]", 2);
        if (parts.length == 2) {
            for (SubSeries sub : SubSeries.values()) {
                if (sub.name().equalsIgnoreCase(parts[0]) || sub.display().equalsIgnoreCase(parts[0])) {
                    return find(sub, parts[1]);
                }
            }
        }
        List<Module> hit = loaded().stream().filter(m -> m.name().equalsIgnoreCase(query)).toList();
        return hit.size() == 1 ? Optional.of(hit.get(0)) : Optional.empty();
    }

    /** Tells every enabled {@link AttackListener} that the player attacked. */
    public void postAttack(ModuleContext ctx) {
        for (Module module : loaded()) {
            if (module.enabled() && module instanceof AttackListener listener) {
                listener.onAttack(ctx);
            }
        }
    }

    public void tick(ModuleContext ctx) {
        for (Module module : loaded()) {
            if (module.enabled()) {
                module.tick(ctx);
            }
        }
    }

    public void render(ModuleContext ctx) {
        for (Module module : loaded()) {
            if (module.enabled()) {
                module.render(ctx);
            }
        }
    }

    public void disableAll() {
        for (Module module : modules) {
            module.setEnabled(false);
        }
    }
}
