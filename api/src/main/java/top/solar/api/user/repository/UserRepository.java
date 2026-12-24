package top.solar.api.user.repository;

import top.solar.api.user.User;

import java.util.Optional;
import java.util.UUID;

/**
 * Lookups are empty for players that are offline or exempted.
 */
public interface UserRepository {
    Optional<User> queryUserByUuid(UUID uuid);

    Optional<User> queryUserByEntityId(int entityId);

    /**
     * Ignores case.
     */
    Optional<User> queryUserByName(String name);
}
