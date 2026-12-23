package top.solar.anticheat.network.processor.prechecks.impl;

import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.network.event.packet.client.FlyingEvent;
import top.solar.anticheat.network.processor.prechecks.PreProcessorCheck;

public final class LargeRotationCheck implements PreProcessorCheck {
    @Override
    public boolean handle(final AcPacketEvent event) {
        if (event instanceof FlyingEvent flying) {

            if (flying.isRotating()) {
                final float yaw = flying.getYaw();
                final float pitch = flying.getPitch();

                return Math.abs(yaw) >= 3.0E7
                        || Math.abs(pitch) >= 3.0E7
                        || !Float.isFinite(yaw)
                        || !Float.isFinite(pitch);
            }
        }

        return false;
    }
}
