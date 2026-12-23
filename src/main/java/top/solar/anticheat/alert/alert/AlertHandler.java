package top.solar.anticheat.alert.alert;

import java.util.Set;
import java.util.UUID;

import top.solar.anticheat.check.Part;

public interface AlertHandler {
    void handle(final Set<UUID> viewers, final Part check, final int violations, final String information);
}
