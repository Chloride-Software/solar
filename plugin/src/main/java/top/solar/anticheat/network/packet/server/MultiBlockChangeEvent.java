package top.solar.anticheat.network.packet.server;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.EventKind;

@Getter
@ToString
@RequiredArgsConstructor
public final class MultiBlockChangeEvent extends AcPacketEvent {
    private final int chunkX;
    private final int chunkZ;
    private final BlockSnapshot[] blocks;

    @Override
    public EventKind kind() {
        return EventKind.MULTI_BLOCK_CHANGE;
    }
}
