package top.solar.anticheat.server.alert.punish;

import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.Check;

public interface PunishmentHandler {
    void punish(final Check check, final Part part);
}
