package top.solar.anticheat;

import co.aikar.commands.PaperCommandManager;
import com.github.retrooper.packetevents.PacketEvents;
import lombok.Getter;
import org.bstats.bukkit.Metrics;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import top.solar.anticheat.alert.AlertManager;
import top.solar.anticheat.alert.ViewerSettings;
import top.solar.anticheat.check.api.CheckManager;
import top.solar.anticheat.command.impl.AlertsCommand;
import top.solar.anticheat.command.impl.ChecksCommand;
import top.solar.anticheat.command.impl.HelpCommand;
import top.solar.anticheat.command.impl.InfoCommand;
import top.solar.anticheat.command.impl.VersionCommand;
import top.solar.anticheat.config.ConfigManager;
import top.solar.anticheat.data.PlayerDataManager;
import top.solar.anticheat.listener.bukkit.RegistrationListener;
import top.solar.anticheat.net.BrandListener;
import top.solar.anticheat.net.EventRouter;
import top.solar.anticheat.net.LoggingSink;
import top.solar.anticheat.net.NetworkService;
import top.solar.anticheat.net.PacketEventsLifecycle;
import top.solar.anticheat.net.PlayerEventSink;
import top.solar.anticheat.util.registry.ServiceRegistry;
import top.solar.anticheat.util.registry.ServiceRegistryImpl;

import java.util.Arrays;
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

    private PlayerDataManager dataManager;
    private CheckManager checkManager;
    private ConfigManager configManager;
    private AlertManager alertManager;
    private NetworkService networkService;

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

        registerMetrics();
        registerManagers();
        registerConfiguration();
        registerListeners();
        registerPacketEvents();
        registerCommands();
    }

    public void end() {
        this.terminatePacketEvents();
        terminateManagers();
    }

    private void registerMetrics() {
        System.setProperty("bstats.relocatecheck", "false");
        new Metrics(this.plugin, 11350);
    }

    private void registerManagers() {
        install(CheckManager.class, new CheckManager());
        install(ConfigManager.class, new ConfigManager());
        install(PlayerDataManager.class, new PlayerDataManager());
        install(AlertManager.class, new AlertManager());
        install(ViewerSettings.class, new ViewerSettings());
        install(BrandListener.class, new BrandListener());
        install(PaperCommandManager.class, new PaperCommandManager(this.plugin));
    }

    private void registerConfiguration() {
        final ConfigManager config = get(ConfigManager.class);

        config.generate();
        config.load();
    }

    private void registerListeners() {
        Bukkit.getPluginManager().registerEvents(new RegistrationListener(), this.plugin);
    }

    private void registerPacketEvents() {
        PacketEventsLifecycle.init();

        final PlayerEventSink router = new EventRouter();
        final PlayerEventSink sink;

        if (Boolean.getBoolean("solar.net.debug")) {
            final LoggingSink logging = new LoggingSink(this.logger);

            sink = (playerId, event) -> {
                logging.accept(playerId, event);
                router.accept(playerId, event);
            };
        } else {
            sink = router;
        }

        this.networkService = new NetworkService(sink, exception -> this.logger.log(Level.WARNING, "Failed to process packet", exception));
        this.networkService.start();
        PacketEvents.getAPI().getEventManager().registerListener(get(BrandListener.class));
    }

    private void terminatePacketEvents() {
        if (this.networkService != null) {
            this.networkService.stop();
            this.networkService = null;
        }

        PacketEventsLifecycle.terminate();
    }

    private void registerCommands() {
        get(PaperCommandManager.class).getCommandReplacements()
                .addReplacement("command", this.plugin.getConfig().getString("command", "solar"));

        Arrays.asList(
                new HelpCommand(),
                new VersionCommand(),
                new AlertsCommand(),
                new InfoCommand(),
                new ChecksCommand()
        ).forEach(command -> {
            get(PaperCommandManager.class).registerCommand(command);
        });
    }

    private void terminateManagers() {
        this.dataManager = null;
        this.checkManager = null;
        this.alertManager = null;
        this.configManager = null;
    }
}