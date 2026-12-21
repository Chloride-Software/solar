package top.solar.anticheat.check.impl.protocol;

import top.solar.anticheat.check.Check;
import top.solar.anticheat.check.api.annotations.CheckManifest;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.core.event.AcPacketEvent;
import top.solar.anticheat.data.PlayerData;
import top.solar.anticheat.version.ProtocolSupport;
import top.solar.anticheat.core.event.packet.client.UseEntityEvent;

@CheckManifest(name = "Protocol", type = "B", description = "Detects for self interaction.", support = ProtocolSupport.ALL)
public final class ProtocolB extends Check implements PacketCheck {
    public ProtocolB(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof UseEntityEvent) {
            if (this.data.getPlayer().getEntityId() == ((UseEntityEvent) event).getEntityId()) {
                this.fail();
            }
        }
    }
}
