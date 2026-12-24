package top.solar.anticheat.check;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Category {
    MOVEMENT("Movement Validation"),
    VELOCITY("Velocity"),
    GROUND_SPOOF("Ground Spoof"),
    TICK_SPEED("Tick Speed"),
    REACH("Reach"),
    KILL_AURA("Kill Aura"),
    COMBAT_BEHAVIOR("Combat Behavior"),
    AUTO_CLICKER("Auto Clicker"),
    SCAFFOLD("Scaffold"),
    BLOCK_INTERACT("Block Interact"),
    INVALID_PROTOCOL("Invalid Protocol");

    private final String displayName;
}
