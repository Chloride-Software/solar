package top.solar.anticheat.user.tracker.impl;

import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.server.AbilitiesEvent;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.user.tracker.Tracker;
import top.solar.anticheat.util.player.TickTimer;

public final class FlightTracker extends Tracker {
    private static final int LANDING_TICKS = 2;

    private final TickTimer ticksSinceRevoked = new TickTimer(this.data);
    private boolean allowed;
    private int pendingRevokes;

    public FlightTracker(final PlayerData data) {
        super(data);
        this.allowed = data.getPlayer().getAllowFlight();
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (!(event instanceof AbilitiesEvent abilities)) return;

        if (this.allowed && !abilities.isFlightAllowed()) {
            ++this.pendingRevokes;
            this.data.getConnectionTracker().confirm(() -> {
                --this.pendingRevokes;
                this.ticksSinceRevoked.reset();
            });
        }

        this.allowed = abilities.isFlightAllowed();
    }

    public boolean canFly() {
        return this.allowed || this.pendingRevokes > 0 || this.ticksSinceRevoked.hasNotPassed(LANDING_TICKS)
                || this.data.getPlayer().getAllowFlight();
    }
}
