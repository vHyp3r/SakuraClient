package io.sakura.subseries.core.event;

import io.sakura.subseries.core.module.Module;

/** Posted when a module turns on or off. */
public record ModuleToggleEvent(Module module, boolean enabled) implements Event {
}
