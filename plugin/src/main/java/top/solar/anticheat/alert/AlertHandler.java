package top.solar.anticheat.alert;

import java.util.Set;
import java.util.UUID;

public interface AlertHandler {
    void handle(final Set<UUID> viewers, final String message, final String hover, final String command);
}
