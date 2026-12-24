package top.solar.anticheat.check.impl.blockinteract;

import org.bukkit.block.Block;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockPlaceEvent;
import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.PartInfo;
import top.solar.anticheat.check.type.BukkitCheck;
import top.solar.anticheat.network.version.ProtocolSupport;
import top.solar.anticheat.user.PlayerData;

@PartInfo(category = Category.BLOCK_INTERACT, name = "AirPlace", description = "Prevents placing blocks against air or liquids.", support = ProtocolSupport.ALL)
public final class AirPlacePart extends Part implements BukkitCheck {
    public AirPlacePart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final Event event) {
        if (!(event instanceof BlockPlaceEvent place) || !this.data.getOverrides().preventAirPlace()) return;

        final Block against = place.getBlockAgainst();
        final boolean invalid = against.isEmpty() || against.isLiquid();

        if (invalid && this.prevent("against: " + against.getType())) place.setCancelled(true);
    }
}
