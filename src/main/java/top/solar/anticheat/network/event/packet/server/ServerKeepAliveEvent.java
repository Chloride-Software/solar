package top.solar.anticheat.network.event.packet.server;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.network.event.EventKind;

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
