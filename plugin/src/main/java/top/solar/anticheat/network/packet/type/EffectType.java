package top.solar.anticheat.network.packet.type;

import java.util.Locale;

public enum EffectType {
    SPEED,
    SLOWNESS,
    HASTE,
    MINING_FATIGUE,
    STRENGTH,
    INSTANT_HEALTH,
    INSTANT_DAMAGE,
    JUMP_BOOST,
    NAUSEA,
    REGENERATION,
    RESISTANCE,
    FIRE_RESISTANCE,
    WATER_BREATHING,
    INVISIBILITY,
    BLINDNESS,
    NIGHT_VISION,
    HUNGER,
    WEAKNESS,
    POISON,
    WITHER,
    HEALTH_BOOST,
    ABSORPTION,
    SATURATION,
    LEVITATION,
    SLOW_FALLING,
    CONDUIT_POWER,
    DOLPHINS_GRACE,
    GLOWING,
    LUCK,
    BAD_LUCK,
    UNKNOWN;

    public static EffectType fromKey(final String key) {
        if (key == null) {
            return UNKNOWN;
        }
        final String normalized = key.toUpperCase(Locale.ROOT);
        switch (normalized) {
            case "SLOW":
                return SLOWNESS;
            case "JUMP":
                return JUMP_BOOST;
            case "FAST_DIGGING":
                return HASTE;
            case "SLOW_DIGGING":
                return MINING_FATIGUE;
            case "INCREASE_DAMAGE":
                return STRENGTH;
            case "HEAL":
                return INSTANT_HEALTH;
            case "HARM":
                return INSTANT_DAMAGE;
            case "CONFUSION":
                return NAUSEA;
            case "DAMAGE_RESISTANCE":
                return RESISTANCE;
            case "UNLUCK":
                return BAD_LUCK;
            default:
                break;
        }
        for (final EffectType type : values()) {
            if (type.name().equals(normalized)) {
                return type;
            }
        }
        return UNKNOWN;
    }
}
