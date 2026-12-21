package top.solar.anticheat.net;

import com.github.retrooper.packetevents.event.ProtocolPacketEvent;
import top.solar.anticheat.core.event.AcPacketEvent;

@FunctionalInterface
public interface PacketDecoder<E extends ProtocolPacketEvent> {
    AcPacketEvent decode(E event);
}
