package top.solar.anticheat.module;

public interface Module {
    void enable();

    default void disable() {
    }
}
