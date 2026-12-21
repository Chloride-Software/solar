package top.solar.anticheat.check.impl.autoclicker;

import top.solar.anticheat.check.Check;
import top.solar.anticheat.check.api.annotations.CheckManifest;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.core.event.AcPacketEvent;
import top.solar.anticheat.data.PlayerData;
import top.solar.anticheat.version.ProtocolSupport;
import top.solar.anticheat.core.event.packet.client.FlyingEvent;
import top.solar.anticheat.core.event.packet.client.SwingEvent;

@CheckManifest(name = "AutoClicker", type = "A", description = "Detects higher click speeds.")
public final class AutoClickerA extends Check implements PacketCheck {
    private int cps, movements;

    public AutoClickerA(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof FlyingEvent) {
            if (++this.movements >= 20) {
                if (this.cps > 20 && !this.data.getActionTracker().isPlacing()) {
                    this.fail("C: %s", this.cps);
                }

                this.cps = 0;
                this.movements = 0;
            }
        } else if (event instanceof SwingEvent) {
            if (!this.data.getActionTracker().isPlacing()) {
                ++this.cps;
            }
        }
    }
}
