package top.solar.anticheat.module;

import top.solar.anticheat.server.config.Settings;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.server.config.ConfigManager;

public final class ConfigModule implements Module {
    @Override
    public void enable() {
        final ConfigManager config = new ConfigManager();
        SolarMain.install(ConfigManager.class, config);

        config.generate();
        config.load();

        SolarMain.install(Settings.class, new Settings(SolarMain.get().getPlugin().getConfig()));
    }
}
