package top.solar.anticheat.network;

import com.github.retrooper.packetevents.event.ProtocolPacketEvent;
import top.solar.anticheat.network.event.AcPacketEvent;

@FunctionalInterface
public interface PacketDecoder<E extends ProtocolPacketEvent> {
    AcPacketEvent decode(E event);
}
