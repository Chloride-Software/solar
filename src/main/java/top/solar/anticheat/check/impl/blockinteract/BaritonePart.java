package top.solar.anticheat.check.impl.blockinteract;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.api.annotations.PartInfo;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.network.version.ProtocolSupport;
import top.solar.anticheat.network.event.packet.client.BlockDigEvent;
import top.solar.anticheat.network.event.type.DigAction;

@PartInfo(category = Category.BLOCK_INTERACT, name = "Baritone", description = "Checks for baritone rotations")
public class BaritonePart extends Part implements PacketCheck {
    public BaritonePart(final PlayerData data) {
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
