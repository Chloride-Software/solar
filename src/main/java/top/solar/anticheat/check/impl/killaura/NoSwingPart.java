package top.solar.anticheat.check.impl.killaura;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.api.annotations.PartInfo;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.network.version.ProtocolSupport;
import top.solar.anticheat.network.event.packet.client.FlyingEvent;
import top.solar.anticheat.network.event.packet.client.SwingEvent;
import top.solar.anticheat.network.event.packet.client.UseEntityEvent;
import top.solar.anticheat.network.event.type.UseAction;

@PartInfo(category = Category.KILL_AURA, name = "NoSwing", description = "Checks for no swing.")
public class NoSwingPart extends Part implements PacketCheck {
    private boolean swung;

    public NoSwingPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof UseEntityEvent) {
            if (((UseEntityEvent) event).getAction() == UseAction.ATTACK && !this.swung) {
                this.fail();
            }
        } else if (event instanceof SwingEvent) {
            this.swung = true;
        } else if (event instanceof FlyingEvent) {
            this.swung = false;
        }
    }
}
