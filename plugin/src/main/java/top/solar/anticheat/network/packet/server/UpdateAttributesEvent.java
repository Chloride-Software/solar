package top.solar.anticheat.network.packet.server;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.EventKind;

import java.util.List;

@Getter
@ToString
@RequiredArgsConstructor
public final class UpdateAttributesEvent extends AcPacketEvent {
    private final int entityId;
    private final List<AttributeSnapshot> attributes;

    @Override
    public EventKind kind() {
        return EventKind.UPDATE_ATTRIBUTES;
    }
}
