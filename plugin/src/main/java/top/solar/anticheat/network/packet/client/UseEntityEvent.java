package top.solar.anticheat.network.packet.client;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.EventKind;
import top.solar.anticheat.network.packet.type.Hand;
import top.solar.anticheat.network.packet.type.UseAction;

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
