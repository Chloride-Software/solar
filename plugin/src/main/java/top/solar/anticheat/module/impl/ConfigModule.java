package top.solar.anticheat.module.impl;

import org.bukkit.plugin.java.JavaPlugin;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.module.Module;
import top.solar.anticheat.server.config.ConfigManager;
import top.solar.anticheat.server.config.Settings;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.user.PlayerDataManager;
import top.solar.api.event.Events;
import top.solar.api.server.event.ReloadEvent;

public final class ConfigModule implements Module {
    public static void reload() {
        ConfigModule.load();
        SolarMain.get(PlayerDataManager.class).getAll().forEach(PlayerData::loadParts);
        SolarMain.get(Events.class).callEvent(new ReloadEvent());
    }

    private static void load() {
        final JavaPlugin plugin = SolarMain.get().getPlugin();
        final ConfigManager config = SolarMain.get(ConfigManager.class);

        config.generate();
        config.load();
        plugin.reloadConfig();

        SolarMain.install(Settings.class, new Settings(plugin.getConfig()));
    }

    @Override
    public void enable() {
        SolarMain.install(ConfigManager.class, new ConfigManager());
        ConfigModule.load();
    }
}
