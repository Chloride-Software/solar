package top.solar.anticheat.check.impl.interact;

import top.solar.anticheat.check.Check;
import top.solar.anticheat.check.api.annotations.CheckManifest;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.core.event.AcPacketEvent;
import top.solar.anticheat.data.PlayerData;
import top.solar.anticheat.version.ProtocolSupport;
import top.solar.anticheat.core.event.packet.client.BlockDigEvent;
import top.solar.anticheat.core.event.type.DigAction;

@CheckManifest(name = "Interact", type = "C", description = "Checks for baritone rotations")
public class InteractC extends Check implements PacketCheck {
    public InteractC(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof BlockDigEvent) {
            if (((BlockDigEvent) event).getAction() != DigAction.FINISH
                    || Math.abs(this.data.getRotationTracker().getPitch()) == 90F) {
                return;
            }

            final float deltaPitch = this.data.getRotationTracker().getDeltaPitch();
            final float lastDeltaPitch = this.data.getRotationTracker().getLastDeltaPitch();

            final float delta = Math.abs(lastDeltaPitch - deltaPitch);

            if (delta < .005 && delta > 0) {
                this.fail("delta=" + delta);
            }
        }
    }
}
