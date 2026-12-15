package io.sakura.subseries.core.event;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/** Very small bus. Platform projects post, modules listen. */
public final class EventBus {
    private final Map<Class<?>, List<Consumer<?>>> listeners = new ConcurrentHashMap<>();

    public <E extends Event> void subscribe(Class<E> type, Consumer<E> listener) {
        listeners.computeIfAbsent(type, k -> new ArrayList<>()).add(listener);
    }

    @SuppressWarnings("unchecked")
    public <E extends Event> void post(E event) {
        List<Consumer<?>> list = listeners.get(event.getClass());
        if (list == null) {
            return;
        }
        for (Consumer<?> listener : List.copyOf(list)) {
            ((Consumer<E>) listener).accept(event);
        }
    }

    public void clear() {
        listeners.clear();
    }
}
