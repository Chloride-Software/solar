package top.solar.anticheat.check.impl.protocol;

import top.solar.anticheat.check.Check;
import top.solar.anticheat.check.api.annotations.CheckManifest;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.core.event.AcPacketEvent;
import top.solar.anticheat.data.PlayerData;
import top.solar.anticheat.version.ProtocolSupport;
import top.solar.anticheat.core.event.packet.client.ClientKeepAliveEvent;

@CheckManifest(name = "Protocol", type = "H", description = "Checks for duplicated packet ids", support = ProtocolSupport.ALL)
public class ProtocolH extends Check implements PacketCheck {
    private long lastId = -1;

    public ProtocolH(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof ClientKeepAliveEvent) {
            final long id = ((ClientKeepAliveEvent) event).getId();

            if (id == this.lastId) {
                this.fail("id=" + id + ", last=" + this.lastId);
            }

            this.lastId = id;
        }
    }
}
