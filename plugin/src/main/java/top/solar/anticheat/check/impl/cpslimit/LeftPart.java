package top.solar.anticheat.check.impl.cpslimit;

import top.solar.anticheat.SolarMain;
import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.PartInfo;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.client.UseEntityEvent;
import top.solar.anticheat.network.packet.type.UseAction;
import top.solar.anticheat.network.version.ProtocolSupport;
import top.solar.anticheat.server.config.Settings;
import top.solar.anticheat.user.PlayerData;

@PartInfo(category = Category.CPS_LIMIT, name = "Left", description = "Limits attacks per second.", support = ProtocolSupport.ALL)
public final class LeftPart extends CpsLimitPart implements PacketCheck {
    public LeftPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof UseEntityEvent use && use.getAction() == UseAction.ATTACK) {
            this.click(event, SolarMain.get(Settings.class).getCpsLimit());
        }
    }
}
