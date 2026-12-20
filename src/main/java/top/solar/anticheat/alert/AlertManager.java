package top.solar.anticheat.alert;

import lombok.Getter;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.alert.alert.AlertHandler;
import top.solar.anticheat.alert.alert.AlertHandlerFactory;
import top.solar.anticheat.alert.punish.PunishmentHandler;
import top.solar.anticheat.alert.punish.PunishmentHandlerFactory;
import top.solar.anticheat.check.Check;
import top.solar.anticheat.data.PlayerData;
import top.solar.anticheat.util.string.ChatUtil;

import java.util.HashSet;
import java.util.Set;

public class AlertManager {
    @Getter
    private final Set<PlayerData> players = new HashSet<>();

    private final String format = ChatUtil.translate(
            "&7[&4AHM&7] &c%player% &7failed &c%check% &7(&cType %type%&7) &cx%vl%%dev%"
    );

    private final AlertHandler alertHandler = new AlertHandlerFactory().build();
    private final PunishmentHandler punishmentHandler = new PunishmentHandlerFactory()
            .setTesting(SolarMain.TEST_MODE)
            .build();

    public boolean toggleAlerts(final PlayerData data) {
        return this.players.contains(data)
                ? !this.players.remove(data)
                : this.players.add(data);
    }

    public void handleAlert(final Check check, final String debug) {
        this.alertHandler.handle(this.players, format, check, debug);
    }

    public void handlePunishment(final Check check) {
        this.punishmentHandler.punish(check);
    }
}
