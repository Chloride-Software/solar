package top.solar.anticheat.check.impl.protocol;

import top.solar.anticheat.check.Check;
import top.solar.anticheat.check.api.annotations.CheckManifest;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.core.event.AcPacketEvent;
import top.solar.anticheat.data.PlayerData;
import top.solar.anticheat.version.ProtocolSupport;
import top.solar.anticheat.core.event.packet.client.SwingEvent;
import top.solar.anticheat.core.event.packet.client.UseEntityEvent;
import top.solar.anticheat.core.event.type.UseAction;

@CheckManifest(name = "Protocol", type = "C", description = "Detects not swinging.")
public final class ProtocolC extends Check implements PacketCheck {
    private int streak;

    public ProtocolC(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof UseEntityEvent) {
            if (((UseEntityEvent) event).getAction() != UseAction.ATTACK) return;

            if (++this.streak > 2) {
                this.fail();
            }
        } else if (event instanceof SwingEvent) {
            this.streak = 0;
        }
    }
}
