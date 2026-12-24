package top.solar.anticheat.user.impl;

import top.solar.anticheat.SolarMain;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.user.PlayerDataManager;
import top.solar.api.user.User;
import top.solar.api.user.repository.UserRepository;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;

public final class SolarUserRepository implements UserRepository {
    @Override
    public Optional<User> queryUserByUuid(final UUID uuid) {
        return Optional.ofNullable(SolarMain.get(PlayerDataManager.class).get(uuid)).map(PlayerData::getUser);
    }

    @Override
    public Optional<User> queryUserByEntityId(final int entityId) {
        return this.find(data -> data.getPlayer().getEntityId() == entityId);
    }

    @Override
    public Optional<User> queryUserByName(final String name) {
        return this.find(data -> data.getPlayer().getName().equalsIgnoreCase(name));
    }

    private Optional<User> find(final Predicate<PlayerData> predicate) {
        return SolarMain.get(PlayerDataManager.class).getAll().stream()
                .filter(predicate)
                .findFirst()
                .map(PlayerData::getUser);
    }
}
