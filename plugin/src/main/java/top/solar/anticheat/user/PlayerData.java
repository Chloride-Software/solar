package top.solar.anticheat.user;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.player.ClientVersion;
import com.github.retrooper.packetevents.protocol.player.User;
import com.github.retrooper.packetevents.wrapper.PacketWrapper;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Check;
import top.solar.anticheat.check.CheckManager;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.type.BukkitCheck;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.check.type.PositionCheck;
import top.solar.anticheat.check.type.RotationCheck;
import top.solar.anticheat.movement.setback.SetbackHandler;
import top.solar.anticheat.movement.update.PositionUpdate;
import top.solar.anticheat.movement.update.RotationUpdate;
import top.solar.anticheat.network.processor.impl.IncomingPacketProcessor;
import top.solar.anticheat.network.processor.impl.OutgoingPacketProcessor;
import top.solar.anticheat.network.version.VersionProfile;
import top.solar.anticheat.server.profiler.Profiler;
import top.solar.anticheat.user.config.PlayerOverrides;
import top.solar.anticheat.user.config.TrustFactor;
import top.solar.anticheat.user.impl.SolarUser;
import top.solar.anticheat.user.tracker.Tracker;
import top.solar.anticheat.user.tracker.impl.ActionTracker;
import top.solar.anticheat.user.tracker.impl.AttributeTracker;
import top.solar.anticheat.user.tracker.impl.ConnectionTracker;
import top.solar.anticheat.user.tracker.impl.EmulationTracker;
import top.solar.anticheat.user.tracker.impl.EntityTracker;
import top.solar.anticheat.user.tracker.impl.ExemptTracker;
import top.solar.anticheat.user.tracker.impl.GhostBlockTracker;
import top.solar.anticheat.user.tracker.impl.MitigationTracker;
import top.solar.anticheat.user.tracker.impl.PendingBlockTracker;
import top.solar.anticheat.user.tracker.impl.PositionTracker;
import top.solar.anticheat.user.tracker.impl.RotationTracker;
import top.solar.anticheat.user.tracker.impl.VelocityTracker;
import top.solar.api.event.Events;
import top.solar.api.user.event.OrdinaryKickEvent;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Getter
@Setter
public final class PlayerData {
    private final Player player;
    private final UUID uuid;
    private final VersionProfile version;
    private final PlayerOverrides overrides = new PlayerOverrides();
    private final top.solar.api.user.User user = new SolarUser(this);
    private final Map<Category, Check> checks = new EnumMap<>(Category.class);

    private final IncomingPacketProcessor incomingPacketProcessor;
    private final OutgoingPacketProcessor outgoingPacketProcessor;

    private final Tracker[] trackers;

    private final PositionTracker positionTracker;
    private final RotationTracker rotationTracker;
    private final ActionTracker actionTracker;
    private final EntityTracker entityTracker;
    private final EmulationTracker emulationTracker;
    private final ConnectionTracker connectionTracker;
    private final AttributeTracker attributeTracker;
    private final VelocityTracker velocityTracker;
    private final GhostBlockTracker ghostBlockTracker;
    private final PendingBlockTracker pendingBlockTracker;
    private final MitigationTracker mitigationTracker;

    private final ExemptTracker exemptTracker;
    private final SetbackHandler setbackHandler;

    private volatile List<Part> parts;

    private volatile List<PacketCheck> packetChecks;
    private volatile List<PositionCheck> positionChecks;
    private volatile List<RotationCheck> rotationChecks;
    private volatile List<BukkitCheck> bukkitChecks;

    private PositionUpdate positionUpdate;
    private RotationUpdate rotationUpdate;

    private int ticks;

    private volatile boolean removed;
    private volatile TrustFactor trustFactor = TrustFactor.ORANGE;

    public PlayerData(final Player player) {
        this.player = player;
        this.uuid = player.getUniqueId();

        final User user = PacketEvents.getAPI().getPlayerManager().getUser(player);
        this.version = new VersionProfile(user == null ? ClientVersion.UNKNOWN : user.getClientVersion(),
                PacketEvents.getAPI().getServerManager().getVersion());

        this.incomingPacketProcessor = new IncomingPacketProcessor(this);
        this.outgoingPacketProcessor = new OutgoingPacketProcessor(this);

        this.trackers = new Tracker[]{
                this.positionTracker = new PositionTracker(this),
                this.rotationTracker = new RotationTracker(this),
                this.actionTracker = new ActionTracker(this),
                this.connectionTracker = new ConnectionTracker(this),
                this.attributeTracker = new AttributeTracker(this),
                this.velocityTracker = new VelocityTracker(this),

                this.ghostBlockTracker = new GhostBlockTracker(this),
                this.pendingBlockTracker = new PendingBlockTracker(this),
                this.entityTracker = new EntityTracker(this),
                this.emulationTracker = new EmulationTracker(this),
                this.mitigationTracker = new MitigationTracker(this),
        };
        this.exemptTracker = new ExemptTracker(this);
        this.setbackHandler = new SetbackHandler(this);

        this.loadParts();
    }

    public void loadParts() {
        final List<Part> loaded = SolarMain.get(CheckManager.class).loadParts(this);

        this.packetChecks = this.select(loaded, PacketCheck.class);
        this.positionChecks = this.select(loaded, PositionCheck.class);
        this.rotationChecks = this.select(loaded, RotationCheck.class);
        this.bukkitChecks = this.select(loaded, BukkitCheck.class);
        this.parts = loaded;
    }

    private <T> List<T> select(final List<Part> parts, final Class<T> type) {
        return parts.stream().filter(type::isInstance).map(type::cast).collect(Collectors.toList());
    }

    public void handle(final Event event) {
        for (final BukkitCheck check : this.bukkitChecks) {
            Profiler.time(check.getClass().getSimpleName(), () -> check.handle(event));
        }
    }

    public void updateTicks() {
        ++this.ticks;
    }

    public boolean haram() {
        return this.haram("Timed out");
    }

    public boolean haram(final String reason) {
        return this.haram(reason, false);
    }

    public boolean haram(final String reason, final boolean apiInitiated) {
        if (this.removed) return false;

        final OrdinaryKickEvent event = new OrdinaryKickEvent(this.user, reason, apiInitiated);
        SolarMain.get(Events.class).callEvent(event);
        if (event.cancelled()) return false;

        Bukkit.getScheduler().runTask(SolarMain.get().getPlugin(), () -> this.player.kickPlayer(event.reason()));

        return true;
    }

    public void send(final PacketWrapper<?> packet) {
        try {
            PacketEvents.getAPI().getPlayerManager().sendPacket(this.player, packet);
        } catch (final Throwable ignored) {
        }
    }
}
