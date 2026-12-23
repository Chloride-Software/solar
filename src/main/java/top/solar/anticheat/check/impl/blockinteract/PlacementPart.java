package top.solar.anticheat.check.impl.blockinteract;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.api.annotations.PartInfo;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.network.version.ProtocolSupport;
import top.solar.anticheat.network.event.packet.client.BlockPlaceEvent;

import java.util.stream.Stream;

@PartInfo(category = Category.BLOCK_INTERACT, name = "Placement", description = "Detects invalid block placements.", support = ProtocolSupport.ALL)
public class PlacementPart extends Part implements PacketCheck {
    public PlacementPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof BlockPlaceEvent place) {

            final float x = place.getCursorX();
            final float y = place.getCursorY();
            final float z = place.getCursorZ();

            if (Stream.of(x, y, z).anyMatch(v -> v > 1.0F || v < 0.0F)) this.fail();
        }
    }
}
