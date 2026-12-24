package top.solar.anticheat.check.impl.cpslimit;

import top.solar.anticheat.check.Part;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.user.PlayerData;

import java.util.ArrayDeque;
import java.util.Deque;

public abstract class CpsLimitPart extends Part {
    private final Deque<Long> clicks = new ArrayDeque<>();

    protected CpsLimitPart(final PlayerData data) {
        super(data);
    }

    protected final void click(final AcPacketEvent event, final double limit) {
        final long now = System.currentTimeMillis();

        while (!this.clicks.isEmpty() && now - this.clicks.peek() >= 1000L) {
            this.clicks.poll();
        }

        if (this.clicks.size() < limit) {
            this.clicks.add(now);
        } else if (this.prevent("limit: " + limit)) {
            event.cancel();
        }
    }
}
