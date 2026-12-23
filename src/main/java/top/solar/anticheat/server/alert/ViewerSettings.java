package top.solar.anticheat.server.alert;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public final class ViewerSettings {
    private final Map<UUID, Boolean> alerts = new ConcurrentHashMap<>();

    public void initialize(final UUID uuid, final boolean enabledByDefault) {
        this.alerts.putIfAbsent(uuid, enabledByDefault);
    }

    public boolean toggleAlerts(final UUID uuid) {
        return this.alerts.merge(uuid, true, (current, ignored) -> !current);
    }

    public Set<UUID> getAlertViewers() {
        return this.alerts.entrySet().stream()
                .filter(Map.Entry::getValue)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
    }
}
