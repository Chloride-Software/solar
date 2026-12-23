package top.solar.anticheat.module;

import top.solar.anticheat.SolarMain;
import top.solar.anticheat.server.alert.AlertManager;
import top.solar.anticheat.server.alert.ViewerSettings;

public final class AlertModule implements Module {
    @Override
    public void enable() {
        SolarMain.install(AlertManager.class, new AlertManager());
        SolarMain.install(ViewerSettings.class, new ViewerSettings());
    }
}
