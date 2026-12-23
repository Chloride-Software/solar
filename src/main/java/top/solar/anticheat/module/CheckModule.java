package top.solar.anticheat.module;

import top.solar.anticheat.SolarMain;
import top.solar.anticheat.check.api.CheckManager;

public final class CheckModule implements Module {
    @Override
    public void enable() {
        SolarMain.install(CheckManager.class, new CheckManager());
    }
}
