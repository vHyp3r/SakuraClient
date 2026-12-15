package io.sakura.subseries.core.event;

import io.sakura.subseries.core.ModuleContext;

/** Posted at the start of every client tick. */
public record TickEvent(long tick, ModuleContext context) implements Event {
}
