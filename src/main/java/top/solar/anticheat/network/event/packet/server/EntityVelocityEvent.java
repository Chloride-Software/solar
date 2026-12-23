package top.solar.anticheat.network.event.packet.server;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.network.event.EventKind;

@Getter
@ToString
@RequiredArgsConstructor
public final class EntityVelocityEvent extends AcPacketEvent {
    private final int entityId;
    private final double x;
    private final double y;
    private final double z;

    @Override
    public EventKind kind() {
        return EventKind.ENTITY_VELOCITY;
    }
}
