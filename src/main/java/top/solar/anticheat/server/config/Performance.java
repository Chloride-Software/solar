package top.solar.anticheat.server.config;

import java.util.Arrays;

public enum Performance {
    NONE,
    CAREFUL,
    PERFORMANT;

    public static Performance parse(final String name) {
        return Arrays.stream(values())
                .filter(performance -> performance.name().equalsIgnoreCase(name))
                .findFirst()
                .orElse(NONE);
    }
}
