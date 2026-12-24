package top.solar.anticheat.server.profiler;

import lombok.experimental.UtilityClass;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.server.config.Settings;
import top.solar.api.server.profiler.Statistic;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@UtilityClass
public class Profiler {
    private final Map<String, Timing> TIMINGS = new ConcurrentHashMap<>();

    public void time(final String label, final Runnable action) {
        if (!SolarMain.get(Settings.class).isSolarProfiler()) {
            action.run();
            return;
        }

        final long start = System.nanoTime();

        try {
            action.run();
        } finally {
            Profiler.timing(label).add(System.nanoTime() - start);
        }
    }

    public Timing timing(final String label) {
        return TIMINGS.computeIfAbsent(label, key -> new Timing());
    }

    public Map<String, Statistic> timings() {
        return Map.copyOf(TIMINGS);
    }

    public List<String> report() {
        return TIMINGS.entrySet().stream()
                .map(entry -> String.format("&6%s &f%.4fms &7(median %.4fms) &fx%d", entry.getKey(),
                        entry.getValue().runningAverage(), entry.getValue().runningMedian(), entry.getValue().sampleCount()))
                .sorted()
                .collect(Collectors.toList());
    }

    public static final class Timing implements Statistic {
        private static final int WINDOW = 512;

        private final long[] samples = new long[WINDOW];
        private long count;

        public synchronized void add(final long nanos) {
            this.samples[(int) (this.count++ % WINDOW)] = nanos;
        }

        @Override
        public double runningAverage() {
            return Arrays.stream(this.recent()).average().orElse(0.0D) / 1.0E6D;
        }

        @Override
        public double runningMedian() {
            final long[] recent = this.recent();
            if (recent.length == 0) return 0.0D;

            Arrays.sort(recent);
            final int middle = recent.length / 2;

            return (recent.length % 2 == 0 ? (recent[middle - 1] + recent[middle]) / 2.0D : recent[middle]) / 1.0E6D;
        }

        @Override
        public double runningDeviation() {
            final long[] recent = this.recent();
            final double average = Arrays.stream(recent).average().orElse(0.0D);

            return Math.sqrt(Arrays.stream(recent)
                    .mapToDouble(sample -> (sample - average) * (sample - average))
                    .average().orElse(0.0D)) / 1.0E6D;
        }

        @Override
        public synchronized long sampleCount() {
            return this.count;
        }

        private synchronized long[] recent() {
            return Arrays.copyOf(this.samples, (int) Math.min(this.count, WINDOW));
        }
    }
}
