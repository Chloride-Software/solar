package top.solar.anticheat.network.packet.server;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.EventKind;

@Getter
@ToString
@RequiredArgsConstructor
public final class DestroyEntitiesEvent extends AcPacketEvent {
    private final int[] entityIds;

    @Override
    public EventKind kind() {
        return EventKind.DESTROY_ENTITIES;
    }
}
