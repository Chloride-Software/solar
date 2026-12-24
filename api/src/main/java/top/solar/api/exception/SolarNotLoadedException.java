package top.solar.api.exception;

/**
 * Solar is missing, not enabled yet or already disabled.
 */
public class SolarNotLoadedException extends Exception {
    public SolarNotLoadedException() {
        super("Solar is not enabled");
    }
}
