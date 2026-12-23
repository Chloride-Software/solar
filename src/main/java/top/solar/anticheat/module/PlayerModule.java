package top.solar.anticheat.module;

import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.player.PlayerDataManager;
import top.solar.anticheat.server.listener.bukkit.RegistrationListener;

@RequiredArgsConstructor
public final class PlayerModule implements Module {
    private final JavaPlugin plugin;

    @Override
    public void enable() {
        SolarMain.install(PlayerDataManager.class, new PlayerDataManager());
        Bukkit.getPluginManager().registerEvents(new RegistrationListener(), this.plugin);
    }
}
