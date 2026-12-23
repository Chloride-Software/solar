package top.solar.anticheat.check;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Category {
    MOVEMENT("Movement"),
    VELOCITY("Velocity"),
    GROUND_SPOOF("GroundSpoof"),
    TICK_SPEED("TickSpeed"),
    REACH("Reach"),
    KILL_AURA("KillAura"),
    COMBAT_BEHAVIOR("CombatBehavior"),
    AUTO_CLICKER("AutoClicker"),
    SCAFFOLD("Scaffold"),
    BLOCK_INTERACT("BlockInteract"),
    INVALID_PROTOCOL("InvalidProtocol");

    private final String displayName;
}
