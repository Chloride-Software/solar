package top.solar.anticheat.check.type;

import top.solar.anticheat.core.event.AcPacketEvent;

public interface PacketCheck {
    void handle(final AcPacketEvent event);
}
