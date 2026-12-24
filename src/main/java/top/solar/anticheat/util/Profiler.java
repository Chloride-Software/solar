package top.solar.anticheat.util;

import lombok.experimental.UtilityClass;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;
import java.util.stream.Collectors;
import java.util.List;

import top.solar.anticheat.SolarMain;
import top.solar.anticheat.server.config.Settings;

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
            final Timing timing = TIMINGS.computeIfAbsent(label, key -> new Timing(new LongAdder(), new LongAdder()));

            timing.nanos().add(System.nanoTime() - start);
            timing.calls().increment();
        }
    }

    public List<String> report() {
        return TIMINGS.entrySet().stream()
                .map(entry -> String.format("&6%s &f%.4fms x%d", entry.getKey(),
                        entry.getValue().nanos().sum() / 1.0E6D / Math.max(1L, entry.getValue().calls().sum()),
                        entry.getValue().calls().sum()))
                .sorted()
                .collect(Collectors.toList());
    }

    private record Timing(LongAdder nanos, LongAdder calls) {
    }
}
