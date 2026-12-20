package top.solar.anticheat.alert.alert;

import top.solar.anticheat.check.Check;
import top.solar.anticheat.data.PlayerData;

import java.util.Set;

public interface AlertHandler {
    void handle(final Set<PlayerData> listeners, final String base, final Check check, final String information);
}
