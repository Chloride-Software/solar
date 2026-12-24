package top.solar.anticheat.player;

import top.solar.anticheat.player.tracker.impl.MitigationTracker;
import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.player.ClientVersion;
import com.github.retrooper.packetevents.protocol.player.User;
import com.github.retrooper.packetevents.wrapper.PacketWrapper;
import lombok.Getter;
import lombok.Setter;
import top.solar.anticheat.movement.setback.SetbackHandler;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.api.CheckManager;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.check.type.PositionCheck;
import top.solar.anticheat.check.type.RotationCheck;
import top.solar.anticheat.player.tracker.Tracker;
import top.solar.anticheat.player.tracker.impl.*;
import top.solar.anticheat.network.processor.impl.IncomingPacketProcessor;
import top.solar.anticheat.network.processor.impl.OutgoingPacketProcessor;
import top.solar.anticheat.movement.update.PositionUpdate;
import top.solar.anticheat.movement.update.RotationUpdate;
import top.solar.anticheat.network.version.VersionProfile;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Getter
@Setter
public final class PlayerData {
    private final Player player;
    private final UUID uuid;
    private final VersionProfile version;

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
    private final MitigationTracker mitigationTracker;

    private final ExemptTracker exemptTracker;
    private final SetbackHandler setbackHandler;

    private final List<Part> parts;

    private final List<PacketCheck> packetChecks;
    private final List<PositionCheck> positionChecks;
    private final List<RotationCheck> rotationChecks;

    private PositionUpdate positionUpdate;
    private RotationUpdate rotationUpdate;

    private int ticks;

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
                this.entityTracker = new EntityTracker(this),
                this.emulationTracker = new EmulationTracker(this),
                this.mitigationTracker = new MitigationTracker(this),
        };
        this.exemptTracker = new ExemptTracker(this);
        this.setbackHandler = new SetbackHandler(this);

        this.parts = SolarMain.get(CheckManager.class).loadParts(this);

        this.packetChecks = this.parts.stream().filter(check -> check instanceof PacketCheck)
                .map(check -> ((PacketCheck) check)).collect(Collectors.toList());
        this.positionChecks = this.parts.stream().filter(check -> check instanceof PositionCheck)
                .map(check -> ((PositionCheck) check)).collect(Collectors.toList());
        this.rotationChecks = this.parts.stream().filter(check -> check instanceof RotationCheck)
                .map(check -> ((RotationCheck) check)).collect(Collectors.toList());
    }

    public void updateTicks() {
        ++this.ticks;
    }

    public void haram() {
        this.haram("Timed out");
    }

    public void haram(final String reason) {
        Bukkit.getScheduler().runTask(SolarMain.get().getPlugin(), () -> this.player.kickPlayer(reason));
    }

    public void send(final PacketWrapper<?> packet) {
        try {
            PacketEvents.getAPI().getPlayerManager().sendPacket(this.player, packet);
        } catch (final Throwable ignored) {
            // vodka coding LLC I feel funny
        }
    }
}
