package top.solar.anticheat.check.impl.protocol;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.api.annotations.PartInfo;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.network.version.ProtocolSupport;
import top.solar.anticheat.network.event.packet.client.UseEntityEvent;

@PartInfo(category = Category.INVALID_PROTOCOL, name = "SelfInteract", description = "Detects for self interaction.", support = ProtocolSupport.ALL)
public final class SelfInteractPart extends Part implements PacketCheck {
    public SelfInteractPart(final PlayerData data) {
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
