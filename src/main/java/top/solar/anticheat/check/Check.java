package top.solar.anticheat.check;

import top.solar.anticheat.server.config.Settings;
import lombok.Getter;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.server.alert.AlertManager;
import top.solar.anticheat.server.config.ConfigManager;
import top.solar.anticheat.player.PlayerData;

import java.util.List;

@Getter
public final class Check {
    private static final int DECAY_SECONDS = 60;

    private final PlayerData data;
    private final Category category;
    private final boolean punishing;
    private final List<String> punishments;
    private final int maxVl;

    private int violations;
    private long lastDecay = System.currentTimeMillis();
    private boolean punished;

    public Check(final PlayerData data, final Category category) {
        this.data = data;
        this.category = category;

        final ConfigManager config = SolarMain.get(ConfigManager.class);
        final String name = category.getDisplayName();

        this.punishing = config.getPunishMap().get(name);
        this.punishments = config.getCommandsMap().get(name);
        this.maxVl = config.getMaxViolationsMap().get(name);
    }

    public synchronized void flag(final Part part, final String debug) {
        this.flag(part, debug, true);
    }

    public synchronized void flag(final Part part, final String debug, boolean alert) {
        if (SolarMain.get().getPlugin().getConfig().getBoolean("exempt_permission")
                && this.data.getPlayer().hasPermission("solar.bypass")) return;

        final AlertManager alertManager = SolarMain.get(AlertManager.class);

        this.applyDecay();

        final int current = ++this.violations;

        if (alert) alertManager.handleAlert(part, current, debug);

        if (this.category == Category.AUTO_CLICKER
                && SolarMain.get(Settings.class).isMitigateAutoClickers()) {
            this.data.getMitigationTracker().restrict();
        }

        this.data.getSetbackHandler().request(this.category);

        if (current >= this.maxVl && !this.punished) {
            this.punished = true;
            alertManager.handlePunishment(this, part);
        }
    }

    public synchronized void notifyMitigation(final String type) {
        SolarMain.get(AlertManager.class).handleMitigation(this.data, type);
    }

    public synchronized int getViolations() {
        this.applyDecay();

        return this.violations;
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
