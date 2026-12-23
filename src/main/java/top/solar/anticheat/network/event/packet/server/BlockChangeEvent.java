package top.solar.anticheat.network.event.packet.server;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.network.event.EventKind;

@Getter
@ToString
@RequiredArgsConstructor
public final class BlockChangeEvent extends AcPacketEvent {
    private final int x;
    private final int y;
    private final int z;
    private final int blockId;

    @Override
    public EventKind kind() {
        return EventKind.BLOCK_CHANGE;
    }
}
