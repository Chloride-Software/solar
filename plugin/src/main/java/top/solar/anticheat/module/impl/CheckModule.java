package top.solar.anticheat.module.impl;

import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.check.CheckManager;
import top.solar.anticheat.listener.CheckListener;
import top.solar.anticheat.module.Module;

@RequiredArgsConstructor
public final class CheckModule implements Module {
    private final JavaPlugin plugin;

    @Override
    public void enable() {
        SolarMain.install(CheckManager.class, new CheckManager());
        Bukkit.getPluginManager().registerEvents(new CheckListener(), this.plugin);
    }
}
