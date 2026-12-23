package top.solar.anticheat.network.event.packet.client;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.network.event.EventKind;
import top.solar.anticheat.network.event.type.Hand;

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
