package top.solar.anticheat.network.packet.server;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.EventKind;

@Getter
@ToString
@RequiredArgsConstructor
public final class AbilitiesEvent extends AcPacketEvent {
    private final boolean flightAllowed;

    @Override
    public EventKind kind() {
        return EventKind.ABILITIES;
    }
}
