package top.solar.api.user.connection;

/**
 * All values are in milliseconds and measured with transactions.
 */
public interface PlayerConnection {
    long latency();

    double latencyAverage();

    double latencyDeviation();
}
