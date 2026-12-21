package top.solar.anticheat.check.impl.aura;

import top.solar.anticheat.check.Check;
import top.solar.anticheat.check.api.annotations.CheckManifest;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.core.event.AcPacketEvent;
import top.solar.anticheat.data.PlayerData;
import top.solar.anticheat.version.ProtocolSupport;
import top.solar.anticheat.core.event.packet.client.FlyingEvent;
import top.solar.anticheat.core.event.packet.client.SwingEvent;
import top.solar.anticheat.core.event.packet.client.UseEntityEvent;
import top.solar.anticheat.core.event.type.UseAction;

@CheckManifest(name = "Aura", type = "C", description = "Checks for no swing.", threshold = 1)
public class AuraC extends Check implements PacketCheck {
    private boolean swung;

    public AuraC(final PlayerData data) {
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
