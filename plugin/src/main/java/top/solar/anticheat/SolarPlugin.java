package top.solar.anticheat;

import org.bukkit.plugin.java.JavaPlugin;
import top.solar.anticheat.network.PacketEventsLifecycle;

public final class SolarPlugin extends JavaPlugin {
    @Override
    public void onLoad() {
        PacketEventsLifecycle.load(this);
    }

    @Override
    public void onEnable() {
        SolarMain.INSTANCE.start(this);
    }

    @Override
    public void onDisable() {
        SolarMain.INSTANCE.end();
    }
}
