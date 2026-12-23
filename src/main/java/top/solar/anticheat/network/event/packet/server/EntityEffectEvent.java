package top.solar.anticheat.network.event.packet.server;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.network.event.EventKind;

@Getter
@ToString
@RequiredArgsConstructor
public final class EntityEffectEvent extends AcPacketEvent {
    private final int entityId;
    private final String effect;
    private final int amplifier;
    private final int duration;

    @Override
    public EventKind kind() {
        return EventKind.ENTITY_EFFECT;
    }
}
