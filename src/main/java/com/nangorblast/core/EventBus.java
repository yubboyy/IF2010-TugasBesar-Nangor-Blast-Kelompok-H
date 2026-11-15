package com.nangorblast.core;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Delivers {@link GameEvent}s to the systems that subscribed to that event type.
 *
 * <p>Listeners run on the publishing thread, while it holds the world lock. They must be quick
 * and must not block or take another lock.
 *
 * <p>Subscriptions normally happen once at start-up, but the maps are concurrent anyway so a
 * late subscribe from another thread can't corrupt them.
 *
 * <p>Pattern: Observer.
 */
public final class EventBus {

    private final Map<Class<? extends GameEvent>, List<Consumer<GameEvent>>> listenersByType =
            new ConcurrentHashMap<>();

    /**
     * Registers a listener for one event type. The {@code Class<E>} token lets the listener
     * receive the exact event type without casting on the caller's side.
     */
    public <E extends GameEvent> void subscribe(Class<E> eventType, Consumer<? super E> listener) {
        Objects.requireNonNull(eventType, "eventType");
        Objects.requireNonNull(listener, "listener");
        listenersByType
                .computeIfAbsent(eventType, type -> new CopyOnWriteArrayList<>())
                .add(event -> listener.accept(eventType.cast(event)));
    }

    public void publish(GameEvent event) {
        Objects.requireNonNull(event, "event");
        for (Consumer<GameEvent> listener : listenersByType.getOrDefault(event.getClass(), List.of())) {
            listener.accept(event);
        }
    }
}
