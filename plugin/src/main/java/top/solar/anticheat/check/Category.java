package top.solar.anticheat.check;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import top.solar.api.check.CheckType;

@Getter
@RequiredArgsConstructor
public enum Category {
    MOVEMENT(CheckType.MOVEMENT),
    VELOCITY(CheckType.VELOCITY),
    GROUND_SPOOF(CheckType.GROUND_SPOOF),
    TICK_SPEED(CheckType.TICK_SPEED),
    REACH(CheckType.REACH),
    KILL_AURA(CheckType.KILL_AURA),
    COMBAT_BEHAVIOR(CheckType.COMBAT_BEHAVIOR),
    AUTO_CLICKER(CheckType.AUTO_CLICKER),
    SCAFFOLD(CheckType.SCAFFOLD),
    BLOCK_INTERACT(CheckType.BLOCK_INTERACT),
    INVALID_PROTOCOL(CheckType.INVALID_PROTOCOL),
    LATENCY_ABUSE(CheckType.LATENCY_ABUSE),
    OCCLUDED_INTERACT(CheckType.OCCLUDED_INTERACT),
    PHASE(CheckType.PHASE),
    INVENTORY(CheckType.INVENTORY),
    CPS_LIMIT(CheckType.CPS_LIMIT),
    RIGHT_CPS_LIMIT(CheckType.RIGHT_CPS_LIMIT);

    private final CheckType type;

    public String getDisplayName() {
        return this.type.displayName();
    }
}
