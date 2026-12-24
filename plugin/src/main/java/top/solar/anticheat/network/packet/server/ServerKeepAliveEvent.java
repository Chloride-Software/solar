package top.solar.anticheat.network.packet.server;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.EventKind;

@Getter
@ToString
@RequiredArgsConstructor
public final class ServerKeepAliveEvent extends AcPacketEvent {
    private final long id;

    @Override
    public EventKind kind() {
        return EventKind.SERVER_KEEP_ALIVE;
    }
}
