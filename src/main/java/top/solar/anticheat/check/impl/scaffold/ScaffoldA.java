package top.solar.anticheat.check.impl.scaffold;

import top.solar.anticheat.check.Check;
import top.solar.anticheat.check.api.annotations.CheckManifest;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.core.event.AcPacketEvent;
import top.solar.anticheat.data.PlayerData;
import top.solar.anticheat.version.ProtocolSupport;
import top.solar.anticheat.core.event.packet.client.BlockPlaceEvent;
import top.solar.anticheat.core.event.type.Face;

@CheckManifest(name = "Scaffold", type = "A", description = "Checks for downwards scaffold.")
public class ScaffoldA extends Check implements PacketCheck {
    public ScaffoldA(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof BlockPlaceEvent) {
            final BlockPlaceEvent place = ((BlockPlaceEvent) event);

            if (place.getFace() == Face.OTHER) return;

            final double offsetY = this.data.getPositionTracker().getY() - place.getY();

            if (place.getFace() == Face.DOWN && offsetY >= 1) {
                this.fail("o: %s", offsetY);
            }
        }
    }
}
