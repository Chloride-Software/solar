package top.solar.anticheat.check;

import lombok.Getter;
import lombok.Setter;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.alert.AlertManager;
import top.solar.anticheat.check.api.Buffer;
import top.solar.anticheat.check.api.annotations.CheckManifest;
import top.solar.anticheat.check.api.enums.CheckState;
import top.solar.anticheat.config.ConfigManager;
import top.solar.anticheat.data.PlayerData;
import top.solar.anticheat.exempt.ExemptType;
import top.solar.anticheat.util.string.ChatUtil;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.List;

@Getter
public abstract class Check {
    protected final PlayerData data;
    protected final Player player;
    protected final Buffer buffer;
    private final CheckManifest info;
    private final String name, type, description;
    private final CheckState state;
    private final int decay;
    private final boolean enabled, punishing;
    private final List<String> punishments;
    private final int maxVl;

    @Setter
    private int violations;

    public Check(final PlayerData data) {
        this.data = data;
        this.player = data.getPlayer();

        if (this.getClass().isAnnotationPresent(CheckManifest.class)) {
            this.info = this.getClass().getDeclaredAnnotation(CheckManifest.class);

            this.name = this.info.name();
            this.type = this.info.type();
            this.description = this.info.description();

            this.state = this.info.state();

            this.decay = this.info.decay();

            this.buffer = new Buffer(this.info.maxBuffer());
        } else {
            this.info = null;
            throw new IllegalStateException("CheckManifest has not been added to " + this.getClass().getName());
        }

        final String name = this.name + "." + this.type;
        final ConfigManager config = SolarMain.get(ConfigManager.class);

        this.enabled = config.getEnabledMap().get(name);
        this.punishing = config.getPunishMap().get(name);
        this.punishments = config.getCommandsMap().get(name);
        this.maxVl = config.getMaxViolationsMap().get(name);
    }

    protected final void fail() {
        this.fail("No information.");
    }

    protected final void fail(final String debug) {
        final AlertManager alertManager = SolarMain.get(AlertManager.class);

        final int current = ++this.violations;

        alertManager.handleAlert(this, current, debug);

        if (current >= this.maxVl) {
            alertManager.handlePunishment(this);
        }
    }

    protected final void fail(final String debug, final Object... params) {
        this.fail(String.format(debug, params));
    }

    protected final boolean isExempt(final ExemptType... exemptTypes) {
        return data.getExemptTracker().isExempt(exemptTypes);
    }

    protected final void debug(final Object object, final Object... objects) {
        data.getPlayer().sendMessage(ChatUtil.translate(
                String.format("&eSolar Debug &8> " + ChatColor.WHITE + object.toString(), objects)));
    }
}
