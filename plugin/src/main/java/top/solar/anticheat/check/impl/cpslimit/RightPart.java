package top.solar.anticheat.check.impl.cpslimit;

import top.solar.anticheat.SolarMain;
import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.PartInfo;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.client.BlockPlaceEvent;
import top.solar.anticheat.network.version.ProtocolSupport;
import top.solar.anticheat.server.config.Settings;
import top.solar.anticheat.user.PlayerData;

@PartInfo(category = Category.RIGHT_CPS_LIMIT, name = "Right", description = "Limits right clicks per second.", support = ProtocolSupport.ALL)
public final class RightPart extends CpsLimitPart implements PacketCheck {
    public RightPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof BlockPlaceEvent) {
            this.click(event, SolarMain.get(Settings.class).getRightCpsLimit());
        }
    }
}
