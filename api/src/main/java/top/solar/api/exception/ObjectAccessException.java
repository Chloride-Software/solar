package top.solar.api.exception;

/**
 * The player behind an API object has left or is no longer tracked.
 */
public class ObjectAccessException extends RuntimeException {
    public ObjectAccessException() {
        super("This player is no longer tracked by Solar");
    }
}
