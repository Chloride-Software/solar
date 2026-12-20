package top.solar.anticheat.alert.punish.impl;

import top.solar.anticheat.alert.punish.PunishmentHandler;
import top.solar.anticheat.check.Check;

public class TestingPunishmentHandler implements PunishmentHandler {
    @Override
    public void punish(final Check check) {
        check.getData().getPlayer().sendMessage(
                "You would have been punished for " + check.getName() + " " + check.getType() + "."
        );
    }
}
