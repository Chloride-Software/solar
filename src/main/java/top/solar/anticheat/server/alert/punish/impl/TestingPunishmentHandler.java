package top.solar.anticheat.server.alert.punish.impl;

import top.solar.anticheat.check.Part;
import top.solar.anticheat.server.alert.punish.PunishmentHandler;
import top.solar.anticheat.check.Check;

public class TestingPunishmentHandler implements PunishmentHandler {
    @Override
    public void punish(final Check check, final Part part) {
        check.getData().getPlayer().sendMessage(
                "You would have been punished for " + check.getCategory().getDisplayName() + "."
        );
    }
}
