package top.solar.anticheat.punishment.impl;

import top.solar.anticheat.punishment.PunishmentHandler;
import top.solar.anticheat.user.PlayerData;
import top.solar.api.check.CheckType;
import top.solar.api.user.event.type.PunishmentType;

import java.util.List;
import java.util.Set;

public class TestingPunishmentHandler implements PunishmentHandler {
    @Override
    public boolean punish(final PlayerData data, final PunishmentType type, final List<String> commands,
                          final Set<CheckType> checkTypes, final String reason) {
        data.getPlayer().sendMessage("You would have been punished (" + type + ") for " + checkTypes + ": " + reason);

        return true;
    }
}
