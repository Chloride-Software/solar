package top.solar.anticheat.network.packet.client;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.EventKind;
import top.solar.anticheat.network.packet.type.DigAction;
import top.solar.anticheat.network.packet.type.Face;

@Getter
@ToString
@RequiredArgsConstructor
public final class BlockDigEvent extends AcPacketEvent {
    private final DigAction action;
    private final int x;
    private final int y;
    private final int z;
    private final Face face;

    @Override
    public EventKind kind() {
        return EventKind.BLOCK_DIG;
    }
}
