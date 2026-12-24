package top.solar.anticheat.check.impl.killaura;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.PartInfo;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.client.FlyingEvent;
import top.solar.anticheat.network.packet.client.UseEntityEvent;
import top.solar.anticheat.network.packet.type.UseAction;
import top.solar.anticheat.user.PlayerData;

@PartInfo(category = Category.KILL_AURA, name = "MultiTarget", description = "Detects attacking multiple entities in a tick.")
public final class MultiTargetPart extends Part implements PacketCheck {
    private int lastTarget;
    private int attacks;

    public MultiTargetPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof UseEntityEvent use) {

            if (use.getAction() == UseAction.ATTACK) {
                final int target = use.getEntityId();

                if (target != this.lastTarget && ++this.attacks > 1) {
                    this.fail("A: %s", this.attacks);
                }

                this.lastTarget = target;
            }
        } else if (event instanceof FlyingEvent) {
            this.attacks = 0;
        }
    }
}
