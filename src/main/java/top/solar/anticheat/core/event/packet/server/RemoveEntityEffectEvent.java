package top.solar.anticheat.core.event.packet.server;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import top.solar.anticheat.core.event.AcPacketEvent;
import top.solar.anticheat.core.event.EventKind;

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
