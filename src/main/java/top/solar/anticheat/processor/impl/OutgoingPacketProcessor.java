package top.solar.anticheat.processor.impl;

import ac.artemis.packet.spigot.wrappers.GPacket;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.data.PlayerData;
import top.solar.anticheat.processor.PacketProcessor;

public final class OutgoingPacketProcessor extends PacketProcessor {
    public OutgoingPacketProcessor(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final GPacket packet) {
        this.handleProcessors(packet, false);

        for (final PacketCheck packetCheck : data.getPacketChecks()) {
            packetCheck.handle(packet);
        }

        this.handleProcessors(packet, true);
    }
}
