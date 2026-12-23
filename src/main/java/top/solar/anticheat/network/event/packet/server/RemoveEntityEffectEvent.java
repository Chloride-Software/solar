package top.solar.anticheat.network.event.packet.server;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.network.event.EventKind;

@Getter
@ToString
@RequiredArgsConstructor
public final class RemoveEntityEffectEvent extends AcPacketEvent {
    private final int entityId;
    private final String effect;

    @Override
    public EventKind kind() {
        return EventKind.REMOVE_ENTITY_EFFECT;
    }
}
