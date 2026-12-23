package top.solar.anticheat.check.type;

import top.solar.anticheat.network.event.AcPacketEvent;

public interface PacketCheck {
    void handle(final AcPacketEvent event);
}
