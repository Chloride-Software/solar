package top.solar.anticheat.check.impl.phase;

import org.bukkit.Location;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerMoveEvent;
import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.PartInfo;
import top.solar.anticheat.check.type.BukkitCheck;
import top.solar.anticheat.network.version.ProtocolSupport;
import top.solar.anticheat.user.PlayerData;

@PartInfo(category = Category.PHASE, name = "Enter", description = "Prevents moving into full blocks.", support = ProtocolSupport.ALL)
public final class EnterPart extends Part implements BukkitCheck {
    public EnterPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final Event event) {
        if (!(event instanceof PlayerMoveEvent move) || !this.data.getOverrides().preventPhase()
                || this.player.getGameMode().name().equals("SPECTATOR") || this.player.isInsideVehicle()) return;

        final Location to = move.getTo();
        final boolean invalid = this.isInside(to) && !this.isInside(move.getFrom());

        if (invalid && this.prevent(String.format("to: %d %d %d", to.getBlockX(), to.getBlockY(), to.getBlockZ()))) {
            move.setTo(move.getFrom());
        }
    }

    private boolean isInside(final Location location) {
        return location.clone().add(0.0D, 0.1D, 0.0D).getBlock().getType().isOccluding()
                && location.clone().add(0.0D, 1.5D, 0.0D).getBlock().getType().isOccluding();
    }
}
