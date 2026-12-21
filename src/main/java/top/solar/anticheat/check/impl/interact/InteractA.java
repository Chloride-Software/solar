package top.solar.anticheat.check.impl.interact;

import top.solar.anticheat.check.Check;
import top.solar.anticheat.check.api.annotations.CheckManifest;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.core.event.AcPacketEvent;
import top.solar.anticheat.data.PlayerData;
import top.solar.anticheat.version.ProtocolSupport;
import top.solar.anticheat.core.event.packet.client.UseEntityEvent;
import top.solar.anticheat.core.event.type.UseAction;

@CheckManifest(name = "Interact", type = "A", description = "Checks for hitting whilst placing.")
public final class InteractA extends Check implements PacketCheck {
    public InteractA(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof UseEntityEvent) {
            final boolean place = this.data.getActionTracker().isPlacing();
            final boolean attack = ((UseEntityEvent) event).getAction() == UseAction.ATTACK;

            if (place && attack) this.fail();
        }
    }
}
