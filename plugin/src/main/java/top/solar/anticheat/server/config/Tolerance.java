package top.solar.anticheat.server.config;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import top.solar.api.user.config.ToleranceLevel;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum Tolerance {
    SEVERE(1.0E-6D, 300L),
    MODERATE(1.0E-4D, 500L),
    BALANCED(1.0E-3D, 750L),
    PERMISSIVE(5.0E-3D, 1000L),
    LENIENT(2.0E-2D, 1500L),
    DISABLED(Double.MAX_VALUE, Long.MAX_VALUE);

    private final double offset;
    private final long blinkMillis;

    public static Tolerance of(final ToleranceLevel level) {
        return Tolerance.valueOf(level.name());
    }

    public static Tolerance parse(final String name) {
        return Arrays.stream(values())
                .filter(tolerance -> tolerance.name().equalsIgnoreCase(name))
                .findFirst()
                .orElse(MODERATE);
    }

    public ToleranceLevel getLevel() {
        return ToleranceLevel.valueOf(this.name());
    }
}
