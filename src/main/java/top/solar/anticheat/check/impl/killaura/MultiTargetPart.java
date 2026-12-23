package top.solar.anticheat.check.impl.killaura;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.api.annotations.PartInfo;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.network.version.ProtocolSupport;
import top.solar.anticheat.network.event.packet.client.FlyingEvent;
import top.solar.anticheat.network.event.packet.client.UseEntityEvent;
import top.solar.anticheat.network.event.type.UseAction;

/**
 * Check to detect players attacking multiple entities in a single tick, indicating multi aura-like behavior.
 */
@PartInfo(category = Category.KILL_AURA, name = "MultiTarget", description = "Detects attacking multiple entities in a tick.")
public final class MultiTargetPart extends Part implements PacketCheck {
    // ID of the last attacked entity
    private int lastTarget;
    // The amount of attacks sent in a tick
    private int attacks;

    public MultiTargetPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof UseEntityEvent use) {

            if (use.getAction() == UseAction.ATTACK) {
                final int target = use.getEntityId();

                // If the target entity is different from the last attacked entity and multiple attacks have occurred.
                if (target != this.lastTarget && ++this.attacks > 1) {
                    this.fail("A: %s", this.attacks);
                }

                this.lastTarget = target;
            }
        } else if (event instanceof FlyingEvent) {
            // Reset attack count when the player is flying (tick changes).
            this.attacks = 0;
        }
    }
}
