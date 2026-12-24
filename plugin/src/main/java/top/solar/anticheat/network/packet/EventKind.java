package top.solar.anticheat.network.packet;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EventKind {
    FLYING(PacketDirection.CLIENT),
    USE_ENTITY(PacketDirection.CLIENT),
    SWING(PacketDirection.CLIENT),
    BLOCK_PLACE(PacketDirection.CLIENT),
    BLOCK_DIG(PacketDirection.CLIENT),
    ENTITY_ACTION(PacketDirection.CLIENT),
    USE_ITEM(PacketDirection.CLIENT),
    TELEPORT_CONFIRM(PacketDirection.CLIENT),
    HELD_ITEM(PacketDirection.CLIENT),
    CLIENT_KEEP_ALIVE(PacketDirection.CLIENT),
    CLIENT_TRANSACTION(PacketDirection.CLIENT),
    SERVER_KEEP_ALIVE(PacketDirection.SERVER),
    SERVER_TRANSACTION(PacketDirection.SERVER),
    ENTITY_RELATIVE_MOVE(PacketDirection.SERVER),
    ENTITY_TELEPORT(PacketDirection.SERVER),
    SPAWN_PLAYER(PacketDirection.SERVER),
    DESTROY_ENTITIES(PacketDirection.SERVER),
    PLAYER_TELEPORT(PacketDirection.SERVER),
    BLOCK_CHANGE(PacketDirection.SERVER),
    MULTI_BLOCK_CHANGE(PacketDirection.SERVER),
    ENTITY_EFFECT(PacketDirection.SERVER),
    REMOVE_ENTITY_EFFECT(PacketDirection.SERVER),
    UPDATE_ATTRIBUTES(PacketDirection.SERVER),
    ABILITIES(PacketDirection.SERVER),
    BLOCK_ACTION(PacketDirection.SERVER),
    EXPLOSION(PacketDirection.SERVER),
    ENTITY_VELOCITY(PacketDirection.SERVER);

    private final PacketDirection direction;
}
