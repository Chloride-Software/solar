package top.solar.anticheat.server.config;

import lombok.Getter;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

@Getter
public final class Settings {
    private final boolean enforceLatency;
    private final boolean detectAndPreventBacktrack;
    private final boolean filtersHealth;
    private final boolean filtersAbsorption;
    private final boolean worldCache;
    private final boolean preventAirPlace;
    private final boolean preventBreakingSurrounded;
    private final boolean preventPhase;
    private final boolean solarProfiler;
    private final boolean preventNoSlowdown;
    private final boolean experimentalDetections;
    private final boolean enableMitigationsAutomatically;
    private final boolean mitigateAutoClickers;
    private final boolean allowAutoClickers;
    private final boolean allowChestStealers;
    private final boolean timeBasedDetections;
    private final boolean exemptElytra;
    private final boolean developerMode;
    private final boolean fileLoggingEnabled;
    private final boolean exemptPermission;
    private final int unstableConnectionLimit;
    private final int timedOutLimit;
    private final Tolerance movementTolerance;
    private final Tolerance blinkTolerance;
    private final Performance performance;
    private final double cpsLimit;
    private final double rightCpsLimit;
    private final int logExpiration;
    private final int submissionInterval;

    public Settings(final FileConfiguration config) {
        this.enforceLatency = config.getBoolean("enforce_latency");
        this.detectAndPreventBacktrack = config.getBoolean("detect_and_prevent_backtrack");
        this.filtersHealth = config.getBoolean("filters.health");
        this.filtersAbsorption = config.getBoolean("filters.absorption");
        this.worldCache = config.getBoolean("world_cache");
        this.preventAirPlace = config.getBoolean("prevent_air_place");
        this.preventBreakingSurrounded = config.getBoolean("prevent_breaking_surrounded");
        this.preventPhase = config.getBoolean("prevent_phase");
        this.solarProfiler = config.getBoolean("solar_profiler");
        this.preventNoSlowdown = config.getBoolean("prevent_no_slowdown");
        this.experimentalDetections = config.getBoolean("experimental_detections");
        this.enableMitigationsAutomatically = config.getBoolean("enable_mitigations_automatically");
        this.mitigateAutoClickers = config.getBoolean("mitigate_auto_clickers");
        this.allowAutoClickers = config.getBoolean("allow_auto_clickers");
        this.allowChestStealers = config.getBoolean("allow_chest_stealers");
        this.timeBasedDetections = config.getBoolean("time_based_detections");
        this.exemptElytra = config.getBoolean("exempt_elytra");
        this.developerMode = config.getBoolean("developer_mode");
        this.fileLoggingEnabled = config.getBoolean("file_logging.enabled");
        this.exemptPermission = config.getBoolean("exempt_permission");
        this.unstableConnectionLimit = config.getInt("unstable_connection_limit", 2750);
        this.timedOutLimit = Math.min(120, config.getInt("timed_out_limit", 25));
        this.movementTolerance = Tolerance.parse(config.getString("movement_tolerance"));
        this.blinkTolerance = Tolerance.parse(config.getString("blink_prevention_tolerance"));
        this.performance = Performance.parse(config.getString("simulation_performance_mode"));
        this.cpsLimit = config.getDouble("cps_limit", 25.0D);
        this.rightCpsLimit = config.getDouble("right_cps_limit", 25.0D);
        this.logExpiration = config.getInt("file_logging.log_expiration", 3);
        this.submissionInterval = config.getInt("file_logging.submission_interval", 10);
    }

    public boolean isBypassing(final Player player) {
        return this.exemptPermission && player.hasPermission("solar.bypass");
    }
}
