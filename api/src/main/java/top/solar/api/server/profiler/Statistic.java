package top.solar.api.server.profiler;

/**
 * Timings in milliseconds. Everything except the sample count covers recent samples only.
 */
public interface Statistic {
    double runningAverage();

    double runningMedian();

    double runningDeviation();

    long sampleCount();
}
