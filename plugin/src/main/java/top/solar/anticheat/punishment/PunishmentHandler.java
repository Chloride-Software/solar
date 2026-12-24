package top.solar.anticheat.punishment;

import top.solar.anticheat.user.PlayerData;
import top.solar.api.check.CheckType;
import top.solar.api.user.event.type.PunishmentType;

import java.util.List;
import java.util.Set;

public interface PunishmentHandler {
    boolean punish(final PlayerData data, final PunishmentType type, final List<String> commands,
                   final Set<CheckType> checkTypes, final String reason);
}
