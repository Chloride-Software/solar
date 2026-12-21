package top.solar.anticheat.check.impl.timer;

import top.solar.anticheat.check.Check;
import top.solar.anticheat.check.api.annotations.CheckManifest;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.core.event.AcPacketEvent;
import top.solar.anticheat.data.PlayerData;
import top.solar.anticheat.version.ProtocolSupport;
import top.solar.anticheat.core.event.packet.client.FlyingEvent;
import top.solar.anticheat.core.event.packet.server.PlayerTeleportEvent;

/**
 * Check to detect increased game tick-rate using a balance system.
 */
@CheckManifest(name = "Timer", type = "A", description = "Uses a balance system to check for increased game tick-rate.")
public final class TimerA extends Check implements PacketCheck {
    private long allowance = -50L, lastFlying;

    public TimerA(final PlayerData data) {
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

                // It's your job to figure out a way to fix this.
                // The grim developer (https://github.com/MWHunter) has made a nice little concept.
                // https://i.imgur.com/Hk2Wb6c.png
                if (this.allowance < -5000L) this.data.haram();

                // Check if allowance is positive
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
