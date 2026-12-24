package top.solar.anticheat.network.packet.client;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.EventKind;
import top.solar.anticheat.network.packet.type.PlayerAction;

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
