package top.solar.api.user.event;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import top.solar.api.check.CheckType;
import top.solar.api.user.User;
import top.solar.api.user.event.type.PunishmentType;

import java.util.Set;

/**
 * Called before the punishment commands run. If cancelled, the player can be punished again after the cool-down.
 */
@Getter
@Accessors(fluent = true)
public final class PunishmentEvent extends UserCancellableEvent {
    private final PunishmentType type;
    /**
     * Empty if the punishment was issued through the API.
     */
    private final Set<CheckType> checkTypes;
    /**
     * Replaces {reason} in the configured commands.
     */
    @Setter
    private String reason;

    public PunishmentEvent(final User user, final PunishmentType type, final Set<CheckType> checkTypes, final String reason) {
        super(user);
        this.type = type;
        this.checkTypes = Set.copyOf(checkTypes);
        this.reason = reason;
    }
}
