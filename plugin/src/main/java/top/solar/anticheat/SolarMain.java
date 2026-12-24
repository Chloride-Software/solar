package top.solar.anticheat;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import top.solar.anticheat.module.ModuleLoader;
import top.solar.anticheat.module.impl.AlertModule;
import top.solar.anticheat.module.impl.ApiModule;
import top.solar.anticheat.module.impl.CheckModule;
import top.solar.anticheat.module.impl.CommandModule;
import top.solar.anticheat.module.impl.ConfigModule;
import top.solar.anticheat.module.impl.MetricsModule;
import top.solar.anticheat.module.impl.MitigationModule;
import top.solar.anticheat.module.impl.NetworkModule;
import top.solar.anticheat.module.impl.PlayerModule;
import top.solar.anticheat.util.registry.ServiceRegistry;
import top.solar.anticheat.util.registry.ServiceRegistryImpl;

import java.util.List;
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
                new CheckModule(plugin),
                new ConfigModule(),
                new AlertModule(),
                new PlayerModule(plugin),
                new NetworkModule(this.logger),
                new MitigationModule(plugin),
                new CommandModule(plugin),
                new ApiModule(this.logger) // this needs to stay last, do NOT touch!
        ));

        if (!loaded) Bukkit.getPluginManager().disablePlugin(plugin);
    }

    public void end() {
        if (this.modules != null) this.modules.disable();
    }
}
