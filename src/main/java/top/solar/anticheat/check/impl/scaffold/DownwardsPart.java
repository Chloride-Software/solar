package top.solar.anticheat.check.impl.scaffold;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.api.annotations.PartInfo;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.network.version.ProtocolSupport;
import top.solar.anticheat.network.event.packet.client.BlockPlaceEvent;
import top.solar.anticheat.network.event.type.Face;

@PartInfo(category = Category.SCAFFOLD, name = "Downwards", description = "Checks for downwards scaffold.")
public class DownwardsPart extends Part implements PacketCheck {
    public DownwardsPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof BlockPlaceEvent place) {

            if (place.getFace() == Face.OTHER) return;

            final double offsetY = this.data.getPositionTracker().getY() - place.getY();

            if (place.getFace() == Face.DOWN && offsetY >= 1) {
                this.fail("o: %s", offsetY);
            }
        }
    }
}
