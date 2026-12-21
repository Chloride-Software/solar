package top.solar.anticheat.processor.impl;

import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.core.event.AcPacketEvent;
import top.solar.anticheat.data.PlayerData;
import top.solar.anticheat.processor.PacketProcessor;

public final class OutgoingPacketProcessor extends PacketProcessor {
    public OutgoingPacketProcessor(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        this.handleProcessors(event, false);

        for (final PacketCheck packetCheck : this.data.getPacketChecks()) {
            packetCheck.handle(event);
        }

        this.handleProcessors(event, true);
    }
}
