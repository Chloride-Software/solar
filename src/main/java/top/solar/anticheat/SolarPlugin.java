package top.solar.anticheat;

import org.bukkit.plugin.java.JavaPlugin;

public final class SolarPlugin extends JavaPlugin {
    @Override
    public void onEnable() {
        SolarMain.INSTANCE.start(this);
    }

    @Override
    public void onDisable() {
        SolarMain.INSTANCE.end();
    }
}
