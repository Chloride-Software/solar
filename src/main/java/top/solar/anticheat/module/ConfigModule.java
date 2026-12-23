package top.solar.anticheat.module;

import top.solar.anticheat.SolarMain;
import top.solar.anticheat.server.config.ConfigManager;

public final class ConfigModule implements Module {
    @Override
    public void enable() {
        final ConfigManager config = new ConfigManager();
        SolarMain.install(ConfigManager.class, config);

        config.generate();
        config.load();
    }
}
