package top.solar.api.event.listener;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import top.solar.api.event.SolarApiEvent;

import java.util.function.Consumer;

/**
 * Handle of a registered listener, needed to unregister it.
 */
@Accessors(fluent = true)
public record RegisteredListener<T extends SolarApiEvent>(Class<T> eventClass, Consumer<? super T> consumer,
                                                          ListenerPriority listenerPriority, boolean ignoreCancelled) {
}
