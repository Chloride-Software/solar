package top.solar.api.user.event;

import top.solar.api.check.Check;
import top.solar.api.user.User;

/**
 * Called before staff are alerted. Cancelling hides the alert, but the violation still counts.
 */
public final class DetectionAlertEvent extends UserCancellableCheckEvent {
    public DetectionAlertEvent(final User user, final Check check, final String chatAlertMessage,
                               final String details, final String actionCommand) {
        super(user, check, chatAlertMessage, details, actionCommand);
    }
}
