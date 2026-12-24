package top.solar.anticheat.check.impl.killaura;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.PartInfo;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.client.UseEntityEvent;
import top.solar.anticheat.network.packet.type.UseAction;
import top.solar.anticheat.user.PlayerData;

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
