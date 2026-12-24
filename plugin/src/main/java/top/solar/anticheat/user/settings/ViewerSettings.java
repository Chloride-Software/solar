package top.solar.anticheat.user.settings;

import top.solar.api.user.settings.AlertSettings;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public final class ViewerSettings {
    private final Map<UUID, Boolean> alerts = new ConcurrentHashMap<>();

    private final Map<UUID, Boolean> mitigations = new ConcurrentHashMap<>();

    public void initializeMitigations(final UUID uuid, final boolean enabledByDefault) {
        this.mitigations.putIfAbsent(uuid, enabledByDefault);
    }

    public boolean toggleMitigations(final UUID uuid) {
        return this.mitigations.merge(uuid, true, (current, ignored) -> !current);
    }

    public Set<UUID> getMitigationViewers() {
        return this.mitigations.entrySet().stream()
                .filter(Map.Entry::getValue)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
    }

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

    public AlertSettings alertSettings(final UUID uuid) {
        return new View(this.alerts, uuid);
    }

    public AlertSettings mitigationSettings(final UUID uuid) {
        return new View(this.mitigations, uuid);
    }

    private record View(Map<UUID, Boolean> viewers, UUID uuid) implements AlertSettings {
        @Override
        public boolean enabled() {
            return this.viewers.getOrDefault(this.uuid, false);
        }

        @Override
        public void setEnabled(final boolean enabled) {
            this.viewers.put(this.uuid, enabled);
        }
    }
}
