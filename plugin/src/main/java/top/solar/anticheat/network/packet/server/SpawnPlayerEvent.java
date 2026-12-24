package top.solar.anticheat.network.packet.server;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.EventKind;

import java.util.UUID;

@Getter
@ToString
@RequiredArgsConstructor
public final class SpawnPlayerEvent extends AcPacketEvent {
    private final int entityId;
    private final UUID uuid;
    private final double x;
    private final double y;
    private final double z;
    private final float yaw;
    private final float pitch;

    @Override
    public EventKind kind() {
        return EventKind.SPAWN_PLAYER;
    }
}
