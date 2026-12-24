package top.solar.anticheat.check.impl.autoclicker;

import top.solar.anticheat.server.config.Settings;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.api.annotations.PartInfo;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.network.version.ProtocolSupport;
import top.solar.anticheat.network.event.packet.client.FlyingEvent;
import top.solar.anticheat.network.event.packet.client.SwingEvent;

@PartInfo(category = Category.AUTO_CLICKER, name = "Rate", description = "Detects higher click speeds.")
public final class RatePart extends Part implements PacketCheck {
    private int cps, movements;

    public RatePart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof FlyingEvent) {
            if (++this.movements >= 20) {
                if (this.cps > SolarMain.get(Settings.class).getCpsLimit() && !this.data.getActionTracker().isPlacing()) {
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
