package top.solar.anticheat.network.event.packet.client;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.network.event.EventKind;
import top.solar.anticheat.network.event.type.PlayerAction;

@Getter
@ToString
@RequiredArgsConstructor
public final class EntityActionEvent extends AcPacketEvent {
    private final int entityId;
    private final PlayerAction action;
    private final int jumpBoost;

    @Override
    public EventKind kind() {
        return EventKind.ENTITY_ACTION;
    }
}
