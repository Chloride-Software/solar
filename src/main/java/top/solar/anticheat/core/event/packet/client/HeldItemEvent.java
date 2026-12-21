package top.solar.anticheat.core.event.packet.client;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import top.solar.anticheat.core.event.AcPacketEvent;
import top.solar.anticheat.core.event.EventKind;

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
