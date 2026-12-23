package top.solar.anticheat.network.processor.prechecks.impl;

import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.network.event.packet.client.FlyingEvent;
import top.solar.anticheat.network.processor.prechecks.PreProcessorCheck;

public final class LargeMoveCheck implements PreProcessorCheck {
    @Override
    public boolean handle(final AcPacketEvent event) {
        if (event instanceof FlyingEvent flying) {

            if (flying.isMoving()) {
                final double x = flying.getX();
                final double y = flying.getY();
                final double z = flying.getZ();

                return Math.abs(x) >= 3.0E7
                        || Math.abs(y) >= 3.0E7
                        || Math.abs(z) >= 3.0E7
                        || !Double.isFinite(x)
                        || !Double.isFinite(y)
                        || !Double.isFinite(z);
            }
        }

        return false;
    }
}
