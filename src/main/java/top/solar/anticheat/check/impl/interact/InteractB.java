package top.solar.anticheat.check.impl.interact;

import top.solar.anticheat.check.Check;
import top.solar.anticheat.check.api.annotations.CheckManifest;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.core.event.AcPacketEvent;
import top.solar.anticheat.data.PlayerData;
import top.solar.anticheat.version.ProtocolSupport;
import top.solar.anticheat.core.event.packet.client.BlockPlaceEvent;

import java.util.stream.Stream;

@CheckManifest(name = "Interact", type = "B", description = "Detects invalid block placements.", support = ProtocolSupport.ALL)
public class InteractB extends Check implements PacketCheck {
    public InteractB(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof BlockPlaceEvent) {
            final BlockPlaceEvent place = ((BlockPlaceEvent) event);

            final float x = place.getCursorX();
            final float y = place.getCursorY();
            final float z = place.getCursorZ();

            if (Stream.of(x, y, z).anyMatch(v -> v > 1.0F || v < 0.0F)) this.fail();
        }
    }
}
