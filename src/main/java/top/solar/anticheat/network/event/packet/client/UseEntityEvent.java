package top.solar.anticheat.network.event.packet.client;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.network.event.EventKind;
import top.solar.anticheat.network.event.type.Hand;
import top.solar.anticheat.network.event.type.UseAction;

@Getter
@ToString
@RequiredArgsConstructor
public final class UseEntityEvent extends AcPacketEvent {
    private final int entityId;
    private final UseAction action;
    private final Hand hand;

    @Override
    public EventKind kind() {
        return EventKind.USE_ENTITY;
    }
}
