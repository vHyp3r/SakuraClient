package io.sakura.subseries.core;

import io.sakura.subseries.core.command.CommandManager;
import io.sakura.subseries.core.config.ConfigManager;
import io.sakura.subseries.core.event.EventBus;
import io.sakura.subseries.core.event.ModuleToggleEvent;
import io.sakura.subseries.core.event.TickEvent;
import io.sakura.subseries.core.keybind.KeybindManager;
import io.sakura.subseries.core.module.Module;
import io.sakura.subseries.core.module.ModuleManager;
import io.sakura.subseries.core.platform.ClientBridge;

import java.util.List;
import java.util.function.Consumer;

/**
 * The client itself. A platform project builds one of these, installs the module catalogs and
 * forwards game ticks and key presses into it.
 */
public final class SakuraClient {
    private final ClientBridge bridge;
    private final ModuleManager modules = new ModuleManager();
    private final ModuleContext context;
    private final KeybindManager keys;
    private final ConfigManager config;
    private final CommandManager commands;
    private final EventBus events = new EventBus();

    public SakuraClient(ClientBridge bridge) {
        this(bridge, ConfigManager.DEFAULT_PATH);
    }

    public SakuraClient(ClientBridge bridge, java.nio.file.Path configPath) {
        this.bridge = bridge;
        modules.setActiveTarget(bridge.target());
        this.context = new ModuleContext(bridge, modules);
        this.keys = new KeybindManager(modules);
        this.config = new ConfigManager(modules, keys, configPath);
        this.commands = new CommandManager(modules, keys, config);
        this.commands.setOutput(bridge::notify);
        modules.addToggleListener(module -> events.post(new ModuleToggleEvent(module, module.enabled())));
    }

    /** Adds one module. Risk and duplicate checks run here. */
    public SakuraClient install(Module module) {
        modules.register(module);
        return this;
    }

    /** Adds every module a catalog class hands back. */
    public SakuraClient installAll(List<? extends Module> list) {
        list.forEach(this::install);
        return this;
    }

    /** Runs a catalog registrar, for example {@code Catalogs::legit}. */
    public SakuraClient catalog(Consumer<SakuraClient> registrar) {
        registrar.accept(this);
        return this;
    }

    public void start() {
        keys.reloadDefaults();
        config.load();
        bridge.notify("Sakura SubSeries " + bridge.platformName() + " ready - "
                + modules.loaded().size() + " modules for " + bridge.target().display());
    }

    public void tick() {
        context.advanceTick();
        events.post(new TickEvent(context.tick(), context));
        modules.tick(context);
    }

    public void frame() {
        modules.render(context);
    }

    /** Feed key presses here. Returns true when a module toggled. */
    public boolean key(int keyCode) {
        return keys.press(keyCode);
    }

    /** Feed chat here. Returns true when the line was a client command. */
    public boolean chat(String message) {
        return commands.handle(message);
    }

    public void notifyToggle(Module module) {
        bridge.notify(module.name() + (module.enabled() ? " on" : " off"));
    }

    public void stop() {
        config.save();
        modules.disableAll();
    }

    public ModuleManager modules() {
        return modules;
    }

    public ModuleContext context() {
        return context;
    }

    public KeybindManager keys() {
        return keys;
    }

    public ConfigManager config() {
        return config;
    }

    public CommandManager commands() {
        return commands;
    }

    public EventBus events() {
        return events;
    }

    public ClientBridge bridge() {
        return bridge;
    }
}
