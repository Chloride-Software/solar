package top.solar.anticheat.check;

import lombok.Getter;
import lombok.Setter;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.check.api.Buffer;
import top.solar.anticheat.check.api.annotations.PartInfo;
import top.solar.anticheat.check.api.enums.CheckState;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.player.exempt.ExemptType;
import top.solar.anticheat.util.string.ChatUtil;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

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

    protected final void notifyMitigation(final String type) {
        this.check.notifyMitigation(type);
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
