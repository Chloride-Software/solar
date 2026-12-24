package top.solar.anticheat.module.impl;

import top.solar.anticheat.SolarMain;
import top.solar.anticheat.alert.AlertManager;
import top.solar.anticheat.module.Module;
import top.solar.anticheat.user.settings.ViewerSettings;

public final class AlertModule implements Module {
    @Override
    public void enable() {
        SolarMain.install(AlertManager.class, new AlertManager());
        SolarMain.install(ViewerSettings.class, new ViewerSettings());
    }
}
