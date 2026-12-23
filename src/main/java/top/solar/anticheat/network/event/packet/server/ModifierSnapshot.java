package top.solar.anticheat.network.event.packet.server;

import java.util.UUID;

import top.solar.anticheat.network.event.type.ModifierOperation;

public record ModifierSnapshot(UUID id, double amount, ModifierOperation operation) {
}
