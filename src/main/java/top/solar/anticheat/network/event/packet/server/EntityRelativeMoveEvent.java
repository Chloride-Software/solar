package top.solar.anticheat.network.event.packet.server;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.network.event.EventKind;

@Getter
@ToString
@RequiredArgsConstructor
public final class EntityRelativeMoveEvent extends AcPacketEvent {
    private final int entityId;
    private final double deltaX;
    private final double deltaY;
    private final double deltaZ;
    private final float yaw;
    private final float pitch;
    private final boolean moving;
    private final boolean rotating;
    private final boolean onGround;

    @Override
    public EventKind kind() {
        return EventKind.ENTITY_RELATIVE_MOVE;
    }
}
