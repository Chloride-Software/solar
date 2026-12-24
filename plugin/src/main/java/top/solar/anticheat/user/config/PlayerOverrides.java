package top.solar.anticheat.user.config;

import top.solar.anticheat.SolarMain;
import top.solar.anticheat.server.config.Settings;
import top.solar.anticheat.server.config.Tolerance;
import top.solar.api.user.config.ConfigOverride;
import top.solar.api.user.config.ToleranceLevel;

public final class PlayerOverrides implements ConfigOverride {
    private volatile Boolean enforceLatency, detectAndPreventBacktrack, preventAirPlace, preventBreakingSurrounded,
            preventPhase, preventNoSlowdown, healthFilter, absorptionFilter;
    private volatile Integer unstableConnectionLimit, timedOutLimit;
    private volatile Tolerance movementTolerance, blinkPreventionTolerance;

    public Tolerance getMovement() {
        final Tolerance override = this.movementTolerance;
        return override == null ? this.settings().getMovementTolerance() : override;
    }

    public Tolerance getBlink() {
        final Tolerance override = this.blinkPreventionTolerance;
        return override == null ? this.settings().getBlinkTolerance() : override;
    }

    @Override
    public boolean enforceLatency() {
        final Boolean override = this.enforceLatency;
        return override == null ? this.settings().isEnforceLatency() : override;
    }

    @Override
    public void enforceLatency(final boolean enabled) {
        this.enforceLatency = enabled;
    }

    @Override
    public boolean detectAndPreventBacktrack() {
        final Boolean override = this.detectAndPreventBacktrack;
        return override == null ? this.settings().isDetectAndPreventBacktrack() : override;
    }

    @Override
    public void detectAndPreventBacktrack(final boolean enabled) {
        this.detectAndPreventBacktrack = enabled;
    }

    @Override
    public boolean preventAirPlace() {
        final Boolean override = this.preventAirPlace;
        return override == null ? this.settings().isPreventAirPlace() : override;
    }

    @Override
    public void preventAirPlace(final boolean enabled) {
        this.preventAirPlace = enabled;
    }

    @Override
    public boolean preventBreakingSurrounded() {
        final Boolean override = this.preventBreakingSurrounded;
        return override == null ? this.settings().isPreventBreakingSurrounded() : override;
    }

    @Override
    public void preventBreakingSurrounded(final boolean enabled) {
        this.preventBreakingSurrounded = enabled;
    }

    @Override
    public boolean preventPhase() {
        final Boolean override = this.preventPhase;
        return override == null ? this.settings().isPreventPhase() : override;
    }

    @Override
    public void preventPhase(final boolean enabled) {
        this.preventPhase = enabled;
    }

    @Override
    public boolean preventNoSlowdown() {
        final Boolean override = this.preventNoSlowdown;
        return override == null ? this.settings().isPreventNoSlowdown() : override;
    }

    @Override
    public void preventNoSlowdown(final boolean enabled) {
        this.preventNoSlowdown = enabled;
    }

    @Override
    public boolean healthFilter() {
        final Boolean override = this.healthFilter;
        return override == null ? this.settings().isFiltersHealth() : override;
    }

    @Override
    public void healthFilter(final boolean enabled) {
        this.healthFilter = enabled;
    }

    @Override
    public boolean absorptionFilter() {
        final Boolean override = this.absorptionFilter;
        return override == null ? this.settings().isFiltersAbsorption() : override;
    }

    @Override
    public void absorptionFilter(final boolean enabled) {
        this.absorptionFilter = enabled;
    }

    @Override
    public int unstableConnectionLimit() {
        final Integer override = this.unstableConnectionLimit;
        return override == null ? this.settings().getUnstableConnectionLimit() : override;
    }

    @Override
    public void unstableConnectionLimit(final int limit) {
        this.unstableConnectionLimit = limit;
    }

    @Override
    public int timedOutLimit() {
        final Integer override = this.timedOutLimit;
        return override == null ? this.settings().getTimedOutLimit() : override;
    }

    @Override
    public void timedOutLimit(final int limit) {
        this.timedOutLimit = Math.min(120, limit);
    }

    @Override
    public ToleranceLevel movementTolerance() {
        return this.getMovement().getLevel();
    }

    @Override
    public void movementTolerance(final ToleranceLevel level) {
        this.movementTolerance = Tolerance.of(level);
    }

    @Override
    public ToleranceLevel blinkPreventionTolerance() {
        return this.getBlink().getLevel();
    }

    @Override
    public void blinkPreventionTolerance(final ToleranceLevel level) {
        this.blinkPreventionTolerance = Tolerance.of(level);
    }

    @Override
    public void reset() {
        this.enforceLatency = null;
        this.detectAndPreventBacktrack = null;
        this.preventAirPlace = null;
        this.preventBreakingSurrounded = null;
        this.preventPhase = null;
        this.preventNoSlowdown = null;
        this.healthFilter = null;
        this.absorptionFilter = null;
        this.unstableConnectionLimit = null;
        this.timedOutLimit = null;
        this.movementTolerance = null;
        this.blinkPreventionTolerance = null;
    }

    private Settings settings() {
        return SolarMain.get(Settings.class);
    }
}
