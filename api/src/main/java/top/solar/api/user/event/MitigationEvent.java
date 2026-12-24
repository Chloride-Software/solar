package top.solar.api.user.event;

import lombok.Getter;
import lombok.experimental.Accessors;
import top.solar.api.check.Check;
import top.solar.api.user.User;

/**
 * Called before Solar sets a player back or blocks an action. Cancelling lets the action through,
 * and for setbacks also discards the violation.
 */
@Getter
@Accessors(fluent = true)
public final class MitigationEvent extends UserCancellableCheckEvent {
    /**
     * Whether staff were told about the same mitigation less than a second ago. These are not sent again.
     */
    private final boolean verbose;

    public MitigationEvent(final User user, final Check check, final String chatAlertMessage,
                           final String details, final String actionCommand, final boolean verbose) {
        super(user, check, chatAlertMessage, details, actionCommand);
        this.verbose = verbose;
    }
}
