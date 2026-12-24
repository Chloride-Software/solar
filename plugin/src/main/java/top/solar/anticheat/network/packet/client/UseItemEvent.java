package top.solar.anticheat.network.packet.client;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.EventKind;
import top.solar.anticheat.network.packet.type.Hand;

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
