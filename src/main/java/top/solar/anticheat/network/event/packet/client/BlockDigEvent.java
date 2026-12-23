package top.solar.anticheat.network.event.packet.client;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.network.event.EventKind;
import top.solar.anticheat.network.event.type.DigAction;
import top.solar.anticheat.network.event.type.Face;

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
