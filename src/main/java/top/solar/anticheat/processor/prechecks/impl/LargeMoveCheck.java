package top.solar.anticheat.processor.prechecks.impl;

import top.solar.anticheat.core.event.AcPacketEvent;
import top.solar.anticheat.core.event.packet.client.FlyingEvent;
import top.solar.anticheat.processor.prechecks.PreProcessorCheck;

public final class LargeMoveCheck implements PreProcessorCheck {
    @Override
    public boolean handle(final AcPacketEvent event) {
        if (event instanceof FlyingEvent) {
            final FlyingEvent flying = ((FlyingEvent) event);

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
