package top.solar.api.user.event;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import top.solar.api.user.User;

/**
 * Called before a kick that is not a punishment, such as a timeout.
 */
@Getter
@Accessors(fluent = true)
public final class OrdinaryKickEvent extends UserCancellableEvent {
    private final boolean apiInitiated;
    @Setter
    private String reason;

    public OrdinaryKickEvent(final User user, final String reason, final boolean apiInitiated) {
        super(user);
        this.reason = reason;
        this.apiInitiated = apiInitiated;
    }
}
