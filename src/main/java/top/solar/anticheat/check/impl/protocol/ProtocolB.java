package top.solar.anticheat.check.impl.protocol;

import ac.artemis.packet.spigot.wrappers.GPacket;
import cc.ghast.packet.wrapper.packet.play.client.GPacketPlayClientUseEntity;
import top.solar.anticheat.check.Check;
import top.solar.anticheat.check.api.annotations.CheckManifest;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.data.PlayerData;

@CheckManifest(name = "Protocol", type = "B", description = "Detects for self interaction.")
public final class ProtocolB extends Check implements PacketCheck {
    public ProtocolB(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final GPacket packet) {
        if (packet instanceof GPacketPlayClientUseEntity) {
            final GPacketPlayClientUseEntity wrapper = (GPacketPlayClientUseEntity) packet;

            if (data.getPlayer().getEntityId() == wrapper.getEntityId()) {
                this.fail();
            }
        }
    }
}
