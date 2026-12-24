package top.solar.anticheat;

import top.solar.anticheat.module.MitigationModule;
import lombok.Getter;
import top.solar.anticheat.module.AlertModule;
import top.solar.anticheat.module.CheckModule;
import top.solar.anticheat.module.CommandModule;
import top.solar.anticheat.module.ConfigModule;
import top.solar.anticheat.module.MetricsModule;
import top.solar.anticheat.module.ModuleLoader;
import top.solar.anticheat.module.NetworkModule;
import top.solar.anticheat.module.PlayerModule;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import top.solar.anticheat.util.registry.ServiceRegistry;
import top.solar.anticheat.util.registry.ServiceRegistryImpl;

import java.util.logging.Level;
import java.util.logging.Logger;

@Getter
public enum SolarMain {
    INSTANCE;

    public static final boolean TEST_MODE = false;

    private final Logger logger = Logger.getLogger("ahm");

    private final ServiceRegistry serviceRegistry = new ServiceRegistryImpl();

    @Getter
    private JavaPlugin plugin;

    private ModuleLoader modules;

    public static SolarMain get() {
        return INSTANCE;
    }

    public static <T> T install(final Class<T> key, final T service) {
        return INSTANCE.serviceRegistry.put(key, service);
    }

    public static <T> T get(final Class<T> tClass) {
        return INSTANCE.serviceRegistry.get(tClass);
    }

    public void start(final JavaPlugin plugin) {
        this.plugin = plugin;

        if (!Bukkit.getVersion().contains("1.8.8")) {
            logger.severe("AntiHaxerman is only compatible with 1.8.8 servers.");
            logger.severe("AntiHaxerman is only compatible with 1.8.8 servers.");
            logger.severe("AntiHaxerman is only compatible with 1.8.8 servers.");

            Bukkit.getPluginManager().disablePlugin(this.plugin);

            return;
        }

        this.modules = new ModuleLoader(this.logger);

        final boolean loaded = this.modules.enable(List.of(
                new MetricsModule(plugin),
                new CheckModule(),
                new ConfigModule(),
                new AlertModule(),
                new PlayerModule(plugin),
                new NetworkModule(this.logger),
                new MitigationModule(plugin),
                new CommandModule(plugin)
        ));

        if (!loaded) Bukkit.getPluginManager().disablePlugin(plugin);
    }

    public void end() {
        if (this.modules != null) this.modules.disable();
    }
}
