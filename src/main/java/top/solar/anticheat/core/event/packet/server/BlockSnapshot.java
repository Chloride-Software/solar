package top.solar.anticheat.core.event.packet.server;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

@Getter
@ToString
@RequiredArgsConstructor
public final class BlockSnapshot {
    private final int x;
    private final int y;
    private final int z;
    private final int blockId;
}
