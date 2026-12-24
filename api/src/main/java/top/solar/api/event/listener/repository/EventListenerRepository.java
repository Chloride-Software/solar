package top.solar.api.event.listener.repository;

import top.solar.api.event.SolarApiEvent;
import top.solar.api.event.listener.ListenerPriority;
import top.solar.api.event.listener.RegisteredListener;

import java.util.function.Consumer;

/**
 * A listener also receives subclasses of the class it is registered for.
 * Listeners are not tied to a plugin, so unregister them when yours is disabled.
 */
public interface EventListenerRepository {
    <T extends SolarApiEvent> RegisteredListener<T> registerListener(Class<T> eventClass, Consumer<T> consumer);

    <T extends SolarApiEvent> RegisteredListener<T> registerListener(Class<T> eventClass, Consumer<T> consumer,
                                                                     ListenerPriority priority);

    /**
     * @param ignoreCancelled whether to skip events another listener already cancelled
     */
    <T extends SolarApiEvent> RegisteredListener<T> registerListener(Class<T> eventClass, Consumer<T> consumer,
                                                                     ListenerPriority priority, boolean ignoreCancelled);

    <T extends SolarApiEvent> void unregisterListener(RegisteredListener<T> listener);
}
