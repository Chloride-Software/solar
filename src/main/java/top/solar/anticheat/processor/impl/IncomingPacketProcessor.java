package top.solar.anticheat.processor.impl;

import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.check.type.PositionCheck;
import top.solar.anticheat.check.type.RotationCheck;
import top.solar.anticheat.core.event.AcPacketEvent;
import top.solar.anticheat.core.event.packet.client.FlyingEvent;
import top.solar.anticheat.data.PlayerData;
import top.solar.anticheat.processor.PacketProcessor;
import top.solar.anticheat.processor.prechecks.PreProcessorManager;

public final class IncomingPacketProcessor extends PacketProcessor {
    public IncomingPacketProcessor(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        for (final PreProcessorManager check : PreProcessorManager.values()) {
            if (check.getPrevention().handle(event)) {
                this.data.haram();
                event.cancel();

                return;
            }
        }

        final boolean flying = event instanceof FlyingEvent;

        if (flying) {
            this.data.updateTicks();
        }

        this.handleProcessors(event, false);

        for (final PacketCheck packetCheck : this.data.getPacketChecks()) {
            packetCheck.handle(event);
        }

        if (flying) {
            for (final PositionCheck positionCheck : this.data.getPositionChecks()) {
                positionCheck.handle(this.data.getPositionUpdate());
            }

            if (((FlyingEvent) event).isRotating()) {
                for (final RotationCheck rotationCheck : this.data.getRotationChecks()) {
                    rotationCheck.handle(this.data.getRotationUpdate());
                }
            }
        }

        this.handleProcessors(event, true);
    }
}
