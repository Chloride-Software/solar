package top.solar.anticheat.check.impl.interact;

import ac.artemis.packet.spigot.wrappers.GPacket;
import ac.artemis.packet.wrapper.client.PacketPlayClientUseEntity;
import cc.ghast.packet.wrapper.mc.PlayerEnums;
import cc.ghast.packet.wrapper.packet.play.client.GPacketPlayClientUseEntity;
import top.solar.anticheat.check.Check;
import top.solar.anticheat.check.api.annotations.CheckManifest;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.data.PlayerData;

@CheckManifest(name = "Interact", type = "A", description = "Checks for hitting whilst placing.")
public final class InteractA extends Check implements PacketCheck {
    public InteractA(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final GPacket packet) {
        if (packet instanceof PacketPlayClientUseEntity) {
            final GPacketPlayClientUseEntity wrapper = ((GPacketPlayClientUseEntity) packet);

            final boolean place = data.getActionTracker().isPlacing();
            final boolean attack = wrapper.getType() == PlayerEnums.UseType.ATTACK;

            if (place && attack) this.fail();
        }
    }
}
