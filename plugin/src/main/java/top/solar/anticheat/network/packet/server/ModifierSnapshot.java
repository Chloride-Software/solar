package top.solar.anticheat.network.packet.server;

import top.solar.anticheat.network.packet.type.ModifierOperation;

import java.util.UUID;

public record ModifierSnapshot(UUID id, double amount, ModifierOperation operation) {
}
