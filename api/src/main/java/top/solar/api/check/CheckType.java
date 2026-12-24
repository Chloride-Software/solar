package top.solar.api.check;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum CheckType {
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
    OCCLUDED_INTERACT("Occluded Interact"),
    INVALID_PROTOCOL("Invalid Protocol"),
    PHASE("Phase"),
    INVENTORY("Inventory"),
    /**
     * Compensated silently, so it never appears in events or alerts.
     */
    LATENCY_ABUSE("Latency Abuse"),
    CPS_LIMIT("Click Limit (Left)"),
    RIGHT_CPS_LIMIT("Click Limit (Right)");

    private final String displayName;
}
