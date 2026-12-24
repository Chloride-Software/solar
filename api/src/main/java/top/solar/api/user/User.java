package top.solar.api.user;

import org.bukkit.entity.Player;
import top.solar.api.exception.ObjectAccessException;
import top.solar.api.user.config.ConfigOverride;
import top.solar.api.user.connection.ClientVersion;
import top.solar.api.user.connection.PlayerConnection;
import top.solar.api.user.settings.AlertSettings;

import java.util.Optional;
import java.util.UUID;

/**
 * A player tracked by Solar. Every method throws {@link ObjectAccessException} once they have left or were exempted.
 */
public interface User {
    String username();

    /**
     * One line summary with the name, version, client and latency.
     */
    String profile();

    int entityId();

    int ticksExisted();

    /**
     * Estimated mouse sensitivity from 0 to 200, or null if it is not known yet.
     */
    Double sensitivity();

    /**
     * Whether the player joined through Floodgate, judged by their UUID.
     */
    boolean bedrock();

    UUID uuid();

    ClientVersion clientVersion();

    PlayerConnection connection();

    ConfigOverride configOverride();

    Optional<Player> bukkitPlayer();

    /**
     * Stops tracking the player until they rejoin. This cannot be undone and invalidates this object.
     */
    void exempt();

    /**
     * An ordinary kick, not a punishment.
     *
     * @return false if a listener cancelled it
     */
    boolean kick(String reason);

    /**
     * Runs the configured kick commands.
     *
     * @return false if it was cancelled or is on cool-down
     */
    boolean issueKickPunishment(String reason);

    /**
     * Runs the configured ban commands.
     *
     * @return false if it was cancelled or is on cool-down
     */
    boolean issueBanPunishment(String reason);

    AlertSettings detectionAlertSettings();

    AlertSettings mitigationAlertSettings();
}
