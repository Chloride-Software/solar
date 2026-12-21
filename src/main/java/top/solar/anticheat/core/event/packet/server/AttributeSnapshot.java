package top.solar.anticheat.core.event.packet.server;

import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

@Getter
@ToString
@RequiredArgsConstructor
public final class AttributeSnapshot {
    private final String key;
    private final double base;
    private final List<ModifierSnapshot> modifiers;
}
