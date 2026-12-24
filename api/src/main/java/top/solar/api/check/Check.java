package top.solar.api.check;

import top.solar.api.user.event.type.PunishmentType;

/**
 * The state of a check at the moment it flagged, safe to keep.
 */
public interface Check {
    CheckType type();

    /**
     * What staff see, for example "Kill Aura".
     */
    String name();

    /**
     * The part of the check that flagged, for example "NoSwing".
     */
    String part();

    boolean punishable();

    PunishmentType punishmentType();

    boolean enabled();

    double punishVl();

    double violationLevel();
}
