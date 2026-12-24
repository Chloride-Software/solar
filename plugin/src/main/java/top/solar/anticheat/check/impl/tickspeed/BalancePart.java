package top.solar.anticheat.check.impl.tickspeed;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.PartInfo;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.client.FlyingEvent;
import top.solar.anticheat.user.PlayerData;

@PartInfo(category = Category.TICK_SPEED, name = "Balance", description = "Compares the client's game time with the time its replies prove has passed.", timeBased = true)
public final class BalancePart extends Part implements PacketCheck {
    private static final long TICK_MILLIS = 50L;
    private static final long DRIFT_MILLIS = 120L;
    private static final int WARMUP_TICKS = 200;

    private long clientTime, provenTime;

    public BalancePart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (!(event instanceof FlyingEvent) || this.data.getPositionTracker().isTeleported()) return;

        final long now = event.getTimestamp();

        if (this.data.getTicks() < WARMUP_TICKS) {
            this.clientTime = this.provenTime;
        } else {
            this.clientTime = Math.max(this.clientTime + TICK_MILLIS, this.provenTime - DRIFT_MILLIS);

            if (this.clientTime > now) {
                if (this.buffer.increase() > 2) this.fail("ahead: " + (this.clientTime - now));
                this.clientTime -= TICK_MILLIS;
            } else {
                this.buffer.decreaseBy(0.005D);
            }
        }

        this.provenTime = this.data.getConnectionTracker().getProvenTime();
    }
}
