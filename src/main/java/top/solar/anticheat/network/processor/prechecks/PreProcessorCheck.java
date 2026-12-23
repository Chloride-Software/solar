package top.solar.anticheat.network.processor.prechecks;

import top.solar.anticheat.network.event.AcPacketEvent;

public interface PreProcessorCheck {
    boolean handle(final AcPacketEvent event);
}
