package top.solar.anticheat.check;

import lombok.Getter;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.alert.AlertManager;
import top.solar.anticheat.server.config.ConfigManager;
import top.solar.anticheat.server.config.Settings;
import top.solar.anticheat.user.PlayerData;

import java.util.List;

@Getter
public final class Check {
    private static final int DECAY_SECONDS = 60;

    private final PlayerData data;
    private final Category category;
    private volatile boolean punishing;
    private volatile List<String> punishments;
    private volatile int maxVl;

    private int violations;
    private long lastDecay = System.currentTimeMillis();
    private boolean punished;

    public Check(final PlayerData data, final Category category) {
        this.data = data;
        this.category = category;
        this.configure();
    }

    public void configure() {
        final ConfigManager config = SolarMain.get(ConfigManager.class);
        final String name = this.category.getDisplayName();

        this.punishing = config.getPunishMap().get(name);
        this.punishments = config.getCommandsMap().get(name);
        this.maxVl = config.getMaxViolationsMap().get(name);
    }

    public synchronized void flag(final Part part, final String debug) {
        this.flag(part, debug, true);
    }

    public synchronized void flag(final Part part, final String debug, final boolean alert) {
        if (this.isIgnored()) return;

        final boolean setback = this.data.getSetbackHandler().handles(this.category);

        this.applyDecay();

        if (setback && !this.mitigate(part, debug)) return;

        ++this.violations;

        if (alert || !setback) SolarMain.get(AlertManager.class).handleAlert(part, this.violations, debug);

        if (this.category == Category.AUTO_CLICKER
                && SolarMain.get(Settings.class).isMitigateAutoClickers()) {
            this.data.getMitigationTracker().restrict();
        }

        if (setback) this.data.getSetbackHandler().request(this.category);

        this.punish(part);
    }

    public synchronized boolean prevent(final Part part, final String debug) {
        if (this.isIgnored()) return false;

        this.applyDecay();

        if (!this.mitigate(part, debug)) return false;

        ++this.violations;
        this.punish(part);

        return true;
    }

    public synchronized void setback(final Part part, final String debug) {
        if (this.isIgnored() || !this.data.getSetbackHandler().handles(this.category)) return;

        if (this.mitigate(part, debug)) this.data.getSetbackHandler().request(this.category);
    }

    public synchronized int getViolations() {
        this.applyDecay();

        return this.violations;
    }

    private boolean isIgnored() {
        return this.data.isRemoved() || SolarMain.get(Settings.class).isBypassing(this.data.getPlayer());
    }

    private boolean mitigate(final Part part, final String debug) {
        return SolarMain.get(AlertManager.class).handleMitigation(this.data, CheckSnapshot.of(part, this.violations), debug);
    }

    private void punish(final Part part) {
        if (this.violations < this.maxVl || this.punished) return;

        this.punished = SolarMain.get(AlertManager.class).handlePunishment(this, part);
    }

    private synchronized void applyDecay() {
        final long now = System.currentTimeMillis();

        if (this.violations == 0) {
            this.lastDecay = now;
            return;
        }

        final long interval = DECAY_SECONDS * 1000L;
        final long steps = (now - this.lastDecay) / interval;

        this.violations = (int) Math.max(0L, this.violations - steps);
        this.lastDecay += steps * interval;
    }
}
