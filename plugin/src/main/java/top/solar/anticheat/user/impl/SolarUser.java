package top.solar.anticheat.user.impl;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.alert.AlertManager;
import top.solar.anticheat.network.listener.BrandListener;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.user.PlayerDataManager;
import top.solar.anticheat.user.settings.ViewerSettings;
import top.solar.api.exception.ObjectAccessException;
import top.solar.api.user.User;
import top.solar.api.user.config.ConfigOverride;
import top.solar.api.user.connection.ClientVersion;
import top.solar.api.user.connection.PlayerConnection;
import top.solar.api.user.event.type.PunishmentType;
import top.solar.api.user.settings.AlertSettings;

import java.lang.ref.WeakReference;
import java.util.Optional;
import java.util.UUID;

public final class SolarUser implements User, ClientVersion, PlayerConnection {
    private final WeakReference<PlayerData> reference;

    public SolarUser(final PlayerData data) {
        this.reference = new WeakReference<>(data);
    }

    @Override
    public String username() {
        return this.data().getPlayer().getName();
    }

    @Override
    public String profile() {
        return String.format("%s (%s, %s, %dms)", this.username(), this.name(), this.brand(), this.latency());
    }

    @Override
    public int entityId() {
        return this.data().getPlayer().getEntityId();
    }

    @Override
    public int ticksExisted() {
        return this.data().getTicks();
    }

    @Override
    public Double sensitivity() {
        final int sensitivity = this.data().getRotationTracker().getSensitivity();
        return sensitivity < 0 ? null : (double) sensitivity;
    }

    @Override
    public boolean bedrock() {
        return this.uuid().getMostSignificantBits() == 0L;
    }

    @Override
    public UUID uuid() {
        return this.data().getUuid();
    }

    @Override
    public ClientVersion clientVersion() {
        this.data();
        return this;
    }

    @Override
    public PlayerConnection connection() {
        this.data();
        return this;
    }

    @Override
    public ConfigOverride configOverride() {
        return this.data().getOverrides();
    }

    @Override
    public Optional<Player> bukkitPlayer() {
        return Optional.ofNullable(Bukkit.getPlayer(this.uuid()));
    }

    @Override
    public void exempt() {
        final PlayerData data = this.data();
        SolarMain.get(PlayerDataManager.class).remove(data.getPlayer());
        data.getMitigationTracker().releaseAll();
    }

    @Override
    public boolean kick(final String reason) {
        return this.data().haram(reason, true);
    }

    @Override
    public boolean issueKickPunishment(final String reason) {
        return SolarMain.get(AlertManager.class).handlePunishment(this.data(), PunishmentType.KICK, reason);
    }

    @Override
    public boolean issueBanPunishment(final String reason) {
        return SolarMain.get(AlertManager.class).handlePunishment(this.data(), PunishmentType.BAN, reason);
    }

    @Override
    public AlertSettings detectionAlertSettings() {
        return SolarMain.get(ViewerSettings.class).alertSettings(this.uuid());
    }

    @Override
    public AlertSettings mitigationAlertSettings() {
        return SolarMain.get(ViewerSettings.class).mitigationSettings(this.uuid());
    }

    @Override
    public int protocolVersion() {
        return this.data().getVersion().client().getProtocolVersion();
    }

    @Override
    public String name() {
        return this.data().getVersion().client().getReleaseName();
    }

    @Override
    public String brand() {
        return SolarMain.get(BrandListener.class).getBrand(this.uuid());
    }

    @Override
    public long latency() {
        return this.data().getConnectionTracker().getLatency();
    }

    @Override
    public double latencyAverage() {
        return Math.max(0.0D, this.data().getConnectionTracker().getAverageLatency());
    }

    @Override
    public double latencyDeviation() {
        return this.data().getConnectionTracker().getLatencyDeviation();
    }

    private PlayerData data() {
        final PlayerData data = this.reference.get();
        if (data == null || data.isRemoved()) throw new ObjectAccessException();

        return data;
    }
}
