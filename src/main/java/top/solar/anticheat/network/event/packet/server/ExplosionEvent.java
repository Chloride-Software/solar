package top.solar.anticheat.network.event.packet.server;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.network.event.EventKind;

@Getter
@ToString
@RequiredArgsConstructor
public final class ExplosionEvent extends AcPacketEvent {
    private final double motionX;
    private final double motionY;
    private final double motionZ;

    @Override
    public EventKind kind() {
        return EventKind.EXPLOSION;
    }
}
