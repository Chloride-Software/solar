package top.solar.anticheat.check.impl.killaura;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.api.annotations.PartInfo;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.network.version.ProtocolSupport;
import top.solar.anticheat.network.event.packet.client.UseEntityEvent;
import top.solar.anticheat.network.event.type.UseAction;

@PartInfo(category = Category.KILL_AURA, name = "WhilePlacing", description = "Checks for hitting whilst placing.")
public final class WhilePlacingPart extends Part implements PacketCheck {
    public WhilePlacingPart(final PlayerData data) {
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
