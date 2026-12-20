package top.solar.anticheat.check.impl.protocol;

import ac.artemis.packet.spigot.wrappers.GPacket;
import cc.ghast.packet.wrapper.mc.PlayerEnums;
import cc.ghast.packet.wrapper.packet.play.client.GPacketPlayClientArmAnimation;
import cc.ghast.packet.wrapper.packet.play.client.GPacketPlayClientUseEntity;
import top.solar.anticheat.check.Check;
import top.solar.anticheat.check.api.annotations.CheckManifest;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.data.PlayerData;

@CheckManifest(name = "Protocol", type = "C", description = "Detects not swinging.")
public final class ProtocolC extends Check implements PacketCheck {
    private int streak;

    public ProtocolC(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final GPacket packet) {
        if (packet instanceof GPacketPlayClientUseEntity) {
            final GPacketPlayClientUseEntity wrapper = ((GPacketPlayClientUseEntity) packet);

            if (wrapper.getType() != PlayerEnums.UseType.ATTACK) return;

            if (++this.streak > 2) {
                this.fail();
            }
        } else if (packet instanceof GPacketPlayClientArmAnimation) {
            this.streak = 0;
        }
    }
}
