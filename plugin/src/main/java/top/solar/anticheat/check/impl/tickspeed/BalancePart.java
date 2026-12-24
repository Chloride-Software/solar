package top.solar.anticheat.check.impl.tickspeed;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.PartInfo;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.client.FlyingEvent;
import top.solar.anticheat.network.packet.server.PlayerTeleportEvent;
import top.solar.anticheat.user.PlayerData;

@PartInfo(category = Category.TICK_SPEED, name = "Balance", description = "Uses a balance system to check for increased game tick-rate.", timeBased = true)
public final class BalancePart extends Part implements PacketCheck {
    private long allowance = -50L, lastFlying;

    public BalancePart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof FlyingEvent) {
            handle:
            {
                if (this.data.getTicks() < 200 || this.lastFlying == 0L) break handle;

                final long delay = event.getTimestamp() - this.lastFlying;

                this.allowance += 50L;
                this.allowance -= delay;

                if (this.allowance < -5000L) this.data.haram();

                if (this.allowance > 0L) {
                    if (this.buffer.increase() > 2) {
                        this.fail("a: " + this.allowance);
                    }

                    this.allowance = -50L;
                } else {
                    this.buffer.decreaseBy(0.001D);
                }
            }

            this.lastFlying = event.getTimestamp();
        } else if (event instanceof PlayerTeleportEvent) {
            this.allowance -= 50L;
        }
    }
}
