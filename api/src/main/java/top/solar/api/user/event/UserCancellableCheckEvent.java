package top.solar.api.user.event;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import top.solar.api.check.Check;
import top.solar.api.user.User;

/**
 * Usually called on the player's netty thread, so do not touch the world from a listener.
 */
@Getter
@Accessors(fluent = true)
public abstract class UserCancellableCheckEvent extends UserCancellableEvent {
    private final Check check;
    /**
     * The message sent to staff, with color codes using the ampersand.
     */
    @Setter
    private String chatAlertMessage;
    /**
     * Debug information shown when hovering the message.
     */
    @Setter
    private String details;
    /**
     * The command run when clicking the message.
     */
    @Setter
    private String actionCommand;

    protected UserCancellableCheckEvent(final User user, final Check check, final String chatAlertMessage,
                                        final String details, final String actionCommand) {
        super(user);
        this.check = check;
        this.chatAlertMessage = chatAlertMessage;
        this.details = details;
        this.actionCommand = actionCommand;
    }
}
