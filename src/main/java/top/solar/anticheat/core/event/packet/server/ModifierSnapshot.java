package top.solar.anticheat.core.event.packet.server;

import java.util.UUID;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import top.solar.anticheat.core.event.type.ModifierOperation;

@Getter
@ToString
@RequiredArgsConstructor
public final class ModifierSnapshot {
    private final UUID id;
    private final double amount;
    private final ModifierOperation operation;
}
