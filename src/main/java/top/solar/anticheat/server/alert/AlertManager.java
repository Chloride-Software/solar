package top.solar.anticheat.server.alert;

import top.solar.anticheat.SolarMain;
import top.solar.anticheat.server.alert.handler.AlertHandler;
import top.solar.anticheat.server.alert.handler.AlertHandlerFactory;
import top.solar.anticheat.server.alert.punish.PunishmentHandler;
import top.solar.anticheat.server.alert.punish.PunishmentHandlerFactory;
import top.solar.anticheat.check.Check;
import top.solar.anticheat.check.Part;


public class AlertManager {
    private final AlertHandler alertHandler = new AlertHandlerFactory().build();
    private final PunishmentHandler punishmentHandler = new PunishmentHandlerFactory()
            .setTesting(SolarMain.TEST_MODE)
            .build();

    public void handleAlert(final Part check, final int violations, final String debug) {
        this.alertHandler.handle(SolarMain.get(ViewerSettings.class).getAlertViewers(), check, violations, debug);
    }

    public void handlePunishment(final Check check) {
        this.punishmentHandler.punish(check);
    }
}
