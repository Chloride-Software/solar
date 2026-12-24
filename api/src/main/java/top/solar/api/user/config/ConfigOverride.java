package top.solar.api.user.config;

/**
 * Settings for a single player. Anything not set follows config.yml, and overrides are gone once they leave.
 */
public interface ConfigOverride {
    boolean enforceLatency();

    void enforceLatency(boolean enabled);

    int unstableConnectionLimit();

    void unstableConnectionLimit(int milliseconds);

    boolean detectAndPreventBacktrack();

    void detectAndPreventBacktrack(boolean enabled);

    int timedOutLimit();

    void timedOutLimit(int seconds);

    ToleranceLevel movementTolerance();

    void movementTolerance(ToleranceLevel level);

    ToleranceLevel blinkPreventionTolerance();

    void blinkPreventionTolerance(ToleranceLevel level);

    boolean preventAirPlace();

    void preventAirPlace(boolean enabled);

    boolean preventBreakingSurrounded();

    void preventBreakingSurrounded(boolean enabled);

    boolean preventPhase();

    void preventPhase(boolean enabled);

    boolean preventNoSlowdown();

    void preventNoSlowdown(boolean enabled);

    /**
     * Hides this player's health from others.
     */
    boolean healthFilter();

    void healthFilter(boolean enabled);

    /**
     * Hides this player's absorption from others.
     */
    boolean absorptionFilter();

    void absorptionFilter(boolean enabled);

    /**
     * Drops every override of this player.
     */
    void reset();
}
