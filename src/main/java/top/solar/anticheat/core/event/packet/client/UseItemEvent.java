package top.solar.anticheat.core.event.packet.client;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import top.solar.anticheat.core.event.AcPacketEvent;
import top.solar.anticheat.core.event.EventKind;
import top.solar.anticheat.core.event.type.Hand;

@Getter
@ToString
@RequiredArgsConstructor
public final class UseItemEvent extends AcPacketEvent {
    private final Hand hand;

    @Override
    public EventKind kind() {
        return EventKind.USE_ITEM;
    }
}
