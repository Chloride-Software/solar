package top.solar.anticheat.check.impl.protocol;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.api.annotations.PartInfo;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.network.version.ProtocolSupport;
import top.solar.anticheat.network.event.packet.client.ClientKeepAliveEvent;

@PartInfo(category = Category.INVALID_PROTOCOL, name = "DuplicateKeepAlive", description = "Checks for duplicated packet ids", support = ProtocolSupport.ALL)
public class DuplicateKeepAlivePart extends Part implements PacketCheck {
    private long lastId = -1;

    public DuplicateKeepAlivePart(final PlayerData data) {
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
