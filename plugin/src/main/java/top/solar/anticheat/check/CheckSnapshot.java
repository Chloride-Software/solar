package top.solar.anticheat.check;

import top.solar.api.check.Check;
import top.solar.api.check.CheckType;
import top.solar.api.user.event.type.PunishmentType;

public record CheckSnapshot(CheckType type, String name, String part, boolean punishable, PunishmentType punishmentType,
                            boolean enabled, double punishVl, double violationLevel) implements Check {
    public static CheckSnapshot of(final Part part, final int violations) {
        return new CheckSnapshot(part.getCheck().getCategory().getType(), part.getName(), part.getType(),
                part.getCheck().isPunishing(), part.getPunishmentType(), true, part.getCheck().getMaxVl(), violations);
    }
}
