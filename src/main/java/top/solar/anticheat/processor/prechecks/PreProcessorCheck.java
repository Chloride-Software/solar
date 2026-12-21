package top.solar.anticheat.processor.prechecks;

import top.solar.anticheat.core.event.AcPacketEvent;

public interface PreProcessorCheck {
    boolean handle(final AcPacketEvent event);
}
