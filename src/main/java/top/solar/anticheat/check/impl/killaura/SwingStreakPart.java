package top.solar.anticheat.check.impl.killaura;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.api.annotations.PartInfo;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.core.event.AcPacketEvent;
import top.solar.anticheat.data.PlayerData;
import top.solar.anticheat.version.ProtocolSupport;
import top.solar.anticheat.core.event.packet.client.SwingEvent;
import top.solar.anticheat.core.event.packet.client.UseEntityEvent;
import top.solar.anticheat.core.event.type.UseAction;

@PartInfo(category = Category.KILL_AURA, name = "SwingStreak", description = "Detects not swinging.")
public final class SwingStreakPart extends Part implements PacketCheck {
    private int streak;

    public SwingStreakPart(final PlayerData data) {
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
