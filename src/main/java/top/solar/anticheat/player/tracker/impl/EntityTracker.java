package top.solar.anticheat.player.tracker.impl;

import lombok.Getter;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.network.event.packet.client.FlyingEvent;
import top.solar.anticheat.network.event.packet.server.DestroyEntitiesEvent;
import top.solar.anticheat.network.event.packet.server.EntityRelativeMoveEvent;
import top.solar.anticheat.network.event.packet.server.EntityTeleportEvent;
import top.solar.anticheat.network.event.packet.server.SpawnPlayerEvent;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.player.tracker.Tracker;
import top.solar.anticheat.util.player.TrackerEntity;

import java.util.HashMap;
import java.util.Map;

@Getter
public final class EntityTracker extends Tracker {
    private final Map<Integer, TrackerEntity> trackerMap = new HashMap<>();

    public EntityTracker(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof EntityRelativeMoveEvent move) {
            final TrackerEntity trackerEntity = this.trackerMap.get(move.getEntityId());

            if (trackerEntity == null) return;

            trackerEntity.send(trackerEntity.getSentX() + move.getDeltaX(),
                    trackerEntity.getSentY() + move.getDeltaY(),
                    trackerEntity.getSentZ() + move.getDeltaZ());
            this.data.getConnectionTracker().confirm(() -> {
                trackerEntity.acknowledge();
                trackerEntity.serverPosX += move.getDeltaX();
                trackerEntity.serverPosY += move.getDeltaY();
                trackerEntity.serverPosZ += move.getDeltaZ();

                trackerEntity.setPosition2(
                        trackerEntity.serverPosX,
                        trackerEntity.serverPosY,
                        trackerEntity.serverPosZ
                );
            });
        } else if (event instanceof EntityTeleportEvent teleport) {
            final TrackerEntity trackerEntity = this.trackerMap.get(teleport.getEntityId());

            if (trackerEntity == null) return;

            trackerEntity.send(teleport.getX(), teleport.getY(), teleport.getZ());
            this.data.getConnectionTracker().confirm(() -> {
                trackerEntity.acknowledge();
                trackerEntity.serverPosX = teleport.getX();
                trackerEntity.serverPosY = teleport.getY();
                trackerEntity.serverPosZ = teleport.getZ();

                final double deltaX = Math.abs(trackerEntity.getPosX() - trackerEntity.serverPosX);
                final double deltaY = Math.abs(trackerEntity.getPosY() - trackerEntity.serverPosY);
                final double deltaZ = Math.abs(trackerEntity.getPosZ() - trackerEntity.serverPosZ);

                if (deltaX < 0.03125D
                        && deltaY < 0.015625D
                        && deltaZ < 0.03125D) {
                    trackerEntity.setPosition2(trackerEntity.getPosX(), trackerEntity.getPosY(), trackerEntity.getPosZ());
                } else {
                    trackerEntity.setPosition2(trackerEntity.serverPosX, trackerEntity.serverPosY, trackerEntity.serverPosZ);
                }
            });
        } else if (event instanceof SpawnPlayerEvent spawn) {
            final TrackerEntity trackerEntity = new TrackerEntity(spawn.getEntityId(), spawn.getUuid(),
                    spawn.getX(), spawn.getY(), spawn.getZ());
            trackerEntity.setPosition(spawn.getX(), spawn.getY(), spawn.getZ());

            this.trackerMap.put(spawn.getEntityId(), trackerEntity);
            this.data.getConnectionTracker().confirm(() -> trackerEntity.setConfirmed(true));
        } else if (event instanceof DestroyEntitiesEvent) {
            for (final int entity : ((DestroyEntitiesEvent) event).getEntityIds()) {
                this.trackerMap.remove(entity);
            }
        }
    }

    @Override
    public void handlePost(final AcPacketEvent event) {
        if (event instanceof FlyingEvent) {
            this.trackerMap.values().forEach(TrackerEntity::update);
        }
    }
}
