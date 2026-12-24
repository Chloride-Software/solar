package top.solar.anticheat.network.listener;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;
import com.github.retrooper.packetevents.wrapper.PacketWrapper;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerBlockChange;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityMetadata;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityRelativeMove;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityRelativeMoveAndRotation;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityTeleport;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityVelocity;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerMultiBlockChange;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSpawnPlayer;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.server.config.Settings;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.user.PlayerDataManager;
import top.solar.anticheat.user.tracker.impl.MitigationTracker;

import java.util.List;
import java.util.UUID;

public final class OutboundGuard extends PacketListenerAbstract {
    private static final int HEALTH_INDEX = 6, ABSORPTION_INDEX = 17;

    public OutboundGuard() {
        super(PacketListenerPriority.LOWEST);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void onPacketSend(final PacketSendEvent event) {
        if (event.isCancelled() || event.getUser() == null || event.getUser().getUUID() == null) return;

        final PlayerData data = SolarMain.get(PlayerDataManager.class).get(event.getUser().getUUID());

        if (data == null) return;

        if (event.getPacketType() == PacketType.Play.Server.ENTITY_METADATA) {
            final WrapperPlayServerEntityMetadata wrapper = new WrapperPlayServerEntityMetadata(event);

            if (data.getEntityTracker().getTrackerMap().containsKey(wrapper.getEntityId())
                    && this.filter(data.getEntityTracker().getTrackerMap().get(wrapper.getEntityId()).getUuid(),
                    wrapper.getEntityMetadata())) {
                event.markForReEncode(true);
            }

            return;
        }

        if (event.getPacketType() == PacketType.Play.Server.SPAWN_PLAYER) {
            final WrapperPlayServerSpawnPlayer wrapper = new WrapperPlayServerSpawnPlayer(event);
            if (this.filter(wrapper.getUUID(), wrapper.getEntityMetadata())) event.markForReEncode(true);

            return;
        }

        final MitigationTracker mitigation = data.getMitigationTracker();

        if (mitigation.isReleasing() || !mitigation.isHolding() && !mitigation.isBlinking()) return;

        final PacketWrapper<?> wrapper = this.wrap(event);

        if (wrapper == null) return;

        mitigation.hold(wrapper);
        event.setCancelled(true);
    }

    @SuppressWarnings("unchecked")
    private boolean filter(final UUID uuid, final List<EntityData<?>> metadata) {
        final PlayerData target = uuid == null ? null : SolarMain.get(PlayerDataManager.class).get(uuid);
        final Settings settings = SolarMain.get(Settings.class);
        final boolean health = target == null ? settings.isFiltersHealth() : target.getOverrides().healthFilter();
        final boolean absorption = target == null ? settings.isFiltersAbsorption() : target.getOverrides().absorptionFilter();
        boolean changed = false;

        for (final EntityData<?> entry : metadata) {
            if (!(entry.getValue() instanceof Float value)) continue;

            if (health && entry.getIndex() == HEALTH_INDEX && value > 0.0F) {
                ((EntityData<Float>) entry).setValue(20.0F);
                changed = true;
            } else if (absorption && entry.getIndex() == ABSORPTION_INDEX) {
                ((EntityData<Float>) entry).setValue(0.0F);
                changed = true;
            }
        }

        return changed;
    }

    private PacketWrapper<?> wrap(final PacketSendEvent event) {
        final PacketTypeCommon type = event.getPacketType();

        if (type == PacketType.Play.Server.ENTITY_RELATIVE_MOVE) return new WrapperPlayServerEntityRelativeMove(event);
        if (type == PacketType.Play.Server.ENTITY_RELATIVE_MOVE_AND_ROTATION)
            return new WrapperPlayServerEntityRelativeMoveAndRotation(event);
        if (type == PacketType.Play.Server.ENTITY_TELEPORT) return new WrapperPlayServerEntityTeleport(event);
        if (type == PacketType.Play.Server.ENTITY_VELOCITY) return new WrapperPlayServerEntityVelocity(event);
        if (type == PacketType.Play.Server.BLOCK_CHANGE) return new WrapperPlayServerBlockChange(event);
        if (type == PacketType.Play.Server.MULTI_BLOCK_CHANGE) return new WrapperPlayServerMultiBlockChange(event);

        return null;
    }
}
