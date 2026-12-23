package top.solar.anticheat.network.event.packet.server;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.network.event.EventKind;

@Getter
@ToString
@RequiredArgsConstructor
public final class PlayerTeleportEvent extends AcPacketEvent {
    private final double x;
    private final double y;
    private final double z;
    private final float yaw;
    private final float pitch;
    private final byte relativeMask;
    private final int teleportId;

    @Override
    public EventKind kind() {
        return EventKind.PLAYER_TELEPORT;
    }

    public boolean isRelativeX() {
        return (this.relativeMask & 0x01) != 0;
    }

    public boolean isRelativeY() {
        return (this.relativeMask & 0x02) != 0;
    }

    public boolean isRelativeZ() {
        return (this.relativeMask & 0x04) != 0;
    }

    public boolean isRelativeYaw() {
        return (this.relativeMask & 0x08) != 0;
    }

    public boolean isRelativePitch() {
        return (this.relativeMask & 0x10) != 0;
    }
}
