package top.solar.anticheat.network.event.packet.client;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.network.event.EventKind;
import top.solar.anticheat.network.event.type.Face;
import top.solar.anticheat.network.event.type.Hand;

@Getter
@ToString
@RequiredArgsConstructor
public final class BlockPlaceEvent extends AcPacketEvent {
    private final int x;
    private final int y;
    private final int z;
    private final Face face;
    private final float cursorX;
    private final float cursorY;
    private final float cursorZ;
    private final boolean hasItem;
    private final Hand hand;

    @Override
    public EventKind kind() {
        return EventKind.BLOCK_PLACE;
    }
}
