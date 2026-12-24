package top.solar.anticheat.network.processor.impl;

import top.solar.anticheat.SolarMain;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.check.type.PositionCheck;
import top.solar.anticheat.check.type.RotationCheck;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.client.FlyingEvent;
import top.solar.anticheat.network.processor.PacketProcessor;
import top.solar.anticheat.network.processor.prechecks.PreProcessorManager;
import top.solar.anticheat.server.config.Settings;
import top.solar.anticheat.server.profiler.Profiler;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.util.player.PlayerUtil;

import java.util.logging.Level;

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
        if (flying) this.data.getSetbackHandler().handleFlying();

        for (final PacketCheck packetCheck : this.data.getPacketChecks()) {
            this.run(packetCheck, () -> packetCheck.handle(event));
        }

        if (flying && !this.data.getSetbackHandler().isActive()
                && !(SolarMain.get(Settings.class).isExemptElytra() && PlayerUtil.isGliding(this.data.getPlayer()))) {
            for (final PositionCheck positionCheck : this.data.getPositionChecks()) {
                this.run(positionCheck, () -> positionCheck.handle(this.data.getPositionUpdate()));
            }

            if (((FlyingEvent) event).isRotating()) {
                for (final RotationCheck rotationCheck : this.data.getRotationChecks()) {
                    this.run(rotationCheck, () -> rotationCheck.handle(this.data.getRotationUpdate()));
                }
            }
        }

        this.handleProcessors(event, true);
    }

    private void run(final Object check, final Runnable action) {
        try {
            Profiler.time(check.getClass().getSimpleName(), action);
        } catch (final Exception exception) {
            SolarMain.get().getLogger().log(Level.WARNING, "Check " + check.getClass().getSimpleName() + " failed", exception);
        }
    }
}
