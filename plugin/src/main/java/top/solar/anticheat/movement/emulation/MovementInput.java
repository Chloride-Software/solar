package top.solar.anticheat.movement.emulation;

public record MovementInput(int forward, int strafe, boolean sprint, boolean lastSprint, boolean jump, boolean using,
                            boolean sneak, boolean attack) {
    public static final MovementInput NONE = new MovementInput(0, 0, false, false, false, false, false, false);
}
