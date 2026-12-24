package top.solar.anticheat.event;

import lombok.RequiredArgsConstructor;
import top.solar.api.event.CancellableSolarEvent;
import top.solar.api.event.Events;
import top.solar.api.event.SolarApiEvent;
import top.solar.api.event.listener.ListenerPriority;
import top.solar.api.event.listener.RegisteredListener;
import top.solar.api.event.listener.repository.EventListenerRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

@RequiredArgsConstructor
public final class EventBus implements Events, EventListenerRepository {
    private final Logger logger;
    private volatile List<RegisteredListener<?>> listeners = List.of();

    @Override
    public EventListenerRepository repository() {
        return this;
    }

    @Override
    public <T extends SolarApiEvent> void callEvent(final T event) {
        for (final RegisteredListener<?> listener : this.listeners) {
            if (!listener.eventClass().isInstance(event)) continue;
            if (listener.ignoreCancelled() && event instanceof CancellableSolarEvent cancellable
                    && cancellable.cancelled()) continue;

            this.call(listener, event);
        }
    }

    @Override
    public <T extends SolarApiEvent> RegisteredListener<T> registerListener(final Class<T> eventClass, final Consumer<T> consumer) {
        return this.registerListener(eventClass, consumer, ListenerPriority.NORMAL);
    }

    @Override
    public <T extends SolarApiEvent> RegisteredListener<T> registerListener(final Class<T> eventClass, final Consumer<T> consumer,
                                                                            final ListenerPriority priority) {
        return this.registerListener(eventClass, consumer, priority, false);
    }

    @Override
    public synchronized <T extends SolarApiEvent> RegisteredListener<T> registerListener(final Class<T> eventClass, final Consumer<T> consumer,
                                                                                         final ListenerPriority priority, final boolean ignoreCancelled) {
        final RegisteredListener<T> listener = new RegisteredListener<>(eventClass, consumer, priority, ignoreCancelled);
        final List<RegisteredListener<?>> updated = new ArrayList<>(this.listeners);
        updated.add(listener);
        updated.sort(Comparator.comparing(RegisteredListener::listenerPriority));
        this.listeners = List.copyOf(updated);

        return listener;
    }

    @Override
    public synchronized <T extends SolarApiEvent> void unregisterListener(final RegisteredListener<T> listener) {
        final List<RegisteredListener<?>> updated = new ArrayList<>(this.listeners);
        updated.remove(listener);
        this.listeners = List.copyOf(updated);
    }

    private <T extends SolarApiEvent> void call(final RegisteredListener<T> listener, final SolarApiEvent event) {
        try {
            listener.consumer().accept(listener.eventClass().cast(event));
        } catch (final Throwable throwable) {
            this.logger.log(Level.WARNING, "An API listener for " + event.getClass().getSimpleName() + " failed", throwable);
        }
    }
}
