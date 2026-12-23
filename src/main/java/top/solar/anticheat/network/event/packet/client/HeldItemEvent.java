package top.solar.anticheat.network.event.packet.client;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.network.event.EventKind;

@Getter
@ToString
@RequiredArgsConstructor
public final class HeldItemEvent extends AcPacketEvent {
    private final int slot;

    @Override
    public EventKind kind() {
        return EventKind.HELD_ITEM;
    }
}
