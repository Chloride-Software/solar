package top.solar.anticheat.module.impl;

import lombok.RequiredArgsConstructor;
import org.bstats.bukkit.Metrics;
import org.bukkit.plugin.java.JavaPlugin;
import top.solar.anticheat.module.Module;

@RequiredArgsConstructor
public final class MetricsModule implements Module {
    private final JavaPlugin plugin;

    @Override
    public void enable() {
        System.setProperty("bstats.relocatecheck", "false");
        new Metrics(this.plugin, 11350);
    }
}
