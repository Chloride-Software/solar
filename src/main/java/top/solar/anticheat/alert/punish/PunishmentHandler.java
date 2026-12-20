package top.solar.anticheat.alert.punish;

import top.solar.anticheat.check.Check;

public interface PunishmentHandler {
    void punish(final Check check);
}
