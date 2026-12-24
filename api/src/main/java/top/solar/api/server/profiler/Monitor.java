package top.solar.api.server.profiler;

import java.util.Map;

/**
 * Nothing is recorded while solar_profiler is disabled.
 */
public interface Monitor {
    Statistic entityTrackingTimings();

    Statistic physicsSimulatorTimings();

    Statistic blockCollisionTimings();

    Statistic transactionTaskTimings();

    /**
     * Every component that has been timed so far, including each check part, by class name.
     */
    Map<String, Statistic> timings();
}
