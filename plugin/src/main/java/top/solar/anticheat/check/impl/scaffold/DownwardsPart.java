package top.solar.anticheat.check.impl.scaffold;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.PartInfo;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.client.BlockPlaceEvent;
import top.solar.anticheat.network.packet.type.Face;
import top.solar.anticheat.user.PlayerData;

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
