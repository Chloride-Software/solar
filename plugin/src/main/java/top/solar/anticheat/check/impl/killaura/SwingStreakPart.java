package top.solar.anticheat.check.impl.killaura;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.PartInfo;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.client.SwingEvent;
import top.solar.anticheat.network.packet.client.UseEntityEvent;
import top.solar.anticheat.network.packet.type.UseAction;
import top.solar.anticheat.user.PlayerData;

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
