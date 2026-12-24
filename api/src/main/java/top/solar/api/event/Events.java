package top.solar.api.event;

import top.solar.api.event.listener.repository.EventListenerRepository;

public interface Events {
    EventListenerRepository repository();

    /**
     * Runs all matching listeners on the calling thread.
     */
    <T extends SolarApiEvent> void callEvent(T event);
}
