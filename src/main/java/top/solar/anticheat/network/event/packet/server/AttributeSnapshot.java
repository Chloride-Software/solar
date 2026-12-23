package top.solar.anticheat.network.event.packet.server;

import java.util.List;

public record AttributeSnapshot(String key, double base, List<ModifierSnapshot> modifiers) {
}
