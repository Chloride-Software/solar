package top.solar.anticheat.server;

import org.bukkit.Bukkit;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.module.impl.ConfigModule;
import top.solar.anticheat.server.profiler.Profiler;
import top.solar.anticheat.user.tracker.impl.ConnectionTracker;
import top.solar.anticheat.user.tracker.impl.EmulationTracker;
import top.solar.anticheat.user.tracker.impl.EntityTracker;
import top.solar.anticheat.user.tracker.impl.PositionTracker;
import top.solar.api.server.Server;
import top.solar.api.server.profiler.Monitor;
import top.solar.api.server.profiler.Statistic;

import java.util.Map;

public final class SolarServer implements Server, Monitor {
    @Override
    public Monitor monitor() {
        return this;
    }

    @Override
    public void reloadConfig() {
        if (Bukkit.isPrimaryThread()) {
            ConfigModule.reload();
        } else {
            Bukkit.getScheduler().runTask(SolarMain.get().getPlugin(), ConfigModule::reload);
        }
    }

    @Override
    public Statistic entityTrackingTimings() {
        return Profiler.timing(EntityTracker.class.getSimpleName());
    }

    @Override
    public Statistic physicsSimulatorTimings() {
        return Profiler.timing(EmulationTracker.class.getSimpleName());
    }

    @Override
    public Statistic blockCollisionTimings() {
        return Profiler.timing(PositionTracker.class.getSimpleName());
    }

    @Override
    public Statistic transactionTaskTimings() {
        return Profiler.timing(ConnectionTracker.class.getSimpleName());
    }

    @Override
    public Map<String, Statistic> timings() {
        return Profiler.timings();
    }
}
