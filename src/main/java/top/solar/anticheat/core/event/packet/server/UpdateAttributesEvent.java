package top.solar.anticheat.core.event.packet.server;

import java.util.List;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import top.solar.anticheat.core.event.AcPacketEvent;
import top.solar.anticheat.core.event.EventKind;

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
