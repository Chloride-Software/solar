package top.solar.anticheat.network.decoder;

import com.github.retrooper.packetevents.event.ProtocolPacketEvent;
import top.solar.anticheat.network.packet.AcPacketEvent;

@FunctionalInterface
public interface PacketDecoder<E extends ProtocolPacketEvent> {
    AcPacketEvent decode(E event);
}
