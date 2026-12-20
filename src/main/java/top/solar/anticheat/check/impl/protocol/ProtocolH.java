package top.solar.anticheat.check.impl.protocol;

import ac.artemis.packet.spigot.wrappers.GPacket;
import ac.artemis.packet.wrapper.client.PacketPlayClientKeepAlive;
import cc.ghast.packet.wrapper.packet.play.client.GPacketPlayClientKeepAlive;
import top.solar.anticheat.check.Check;
import top.solar.anticheat.check.api.annotations.CheckManifest;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.data.PlayerData;

@CheckManifest(name = "Protocol", type = "H", description = "Checks for duplicated packet ids")
public class ProtocolH extends Check implements PacketCheck {
    private long lastId = -1;

    public ProtocolH(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final GPacket packet) {
        if (packet instanceof PacketPlayClientKeepAlive) {
            final GPacketPlayClientKeepAlive wrapper = (GPacketPlayClientKeepAlive) packet;

            final long id = wrapper.getId();

            if (id == this.lastId) {
                fail("id=" + id + ", last=" + lastId);
            }

            this.lastId = id;
        }
    }
}
