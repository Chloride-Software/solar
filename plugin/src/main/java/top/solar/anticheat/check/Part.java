package top.solar.anticheat.check;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.user.exempt.ExemptType;
import top.solar.anticheat.util.string.ChatUtil;
import top.solar.api.user.event.type.PunishmentType;

@Getter
public abstract class Part {
    protected final PlayerData data;
    protected final Player player;
    protected final Buffer buffer;
    private final PartInfo info;
    private final String type, description;
    private final CheckState state;

    @Setter
    private Check check;

    public Part(final PlayerData data) {
        this.data = data;
        this.player = data.getPlayer();
        this.info = this.getClass().getDeclaredAnnotation(PartInfo.class);

        if (this.info == null) {
            throw new IllegalStateException("PartInfo has not been added to " + this.getClass().getName());
        }

        this.type = this.info.name();
        this.description = this.info.description();
        this.state = this.info.state();
        this.buffer = new Buffer(this.info.maxBuffer());
    }

    public final String getName() {
        return this.info.category().getDisplayName();
    }

    public final PunishmentType getPunishmentType() {
        return this.state == CheckState.STABLE ? PunishmentType.BAN : PunishmentType.KICK;
    }

    protected final void fail() {
        this.fail("No information.");
    }

    protected final void fail(final String debug) {
        this.check.flag(this, debug);
    }

    protected final void failNoAlert() {
        this.failNoAlert("No information.");
    }

    protected final void failNoAlert(final String debug) {
        this.check.flag(this, debug, false);
    }

    protected final void setback(final String debug) {
        this.check.setback(this, debug);
    }

    protected final boolean prevent(final String debug) {
        return this.check.prevent(this, debug);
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

    @RequiredArgsConstructor
    public static final class Buffer {
        private final double max;
        private double value;

        public double increase() {
            return this.increaseBy(1.0D);
        }

        public double increaseBy(final double amount) {
            return this.value = Math.min(this.max, this.value + amount);
        }

        public double decreaseBy(final double amount) {
            return this.value = Math.max(0.0D, this.value - amount);
        }
    }
}
