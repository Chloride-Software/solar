package top.solar.anticheat.core.event.packet.server;

import java.util.UUID;

import top.solar.anticheat.core.event.type.ModifierOperation;

public record ModifierSnapshot(UUID id, double amount, ModifierOperation operation) {
}
