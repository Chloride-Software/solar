package top.solar.anticheat.user.tracker.impl;

import lombok.Getter;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.client.EntityActionEvent;
import top.solar.anticheat.network.packet.server.AttributeSnapshot;
import top.solar.anticheat.network.packet.server.EntityEffectEvent;
import top.solar.anticheat.network.packet.server.RemoveEntityEffectEvent;
import top.solar.anticheat.network.packet.server.UpdateAttributesEvent;
import top.solar.anticheat.network.packet.type.EffectType;
import top.solar.anticheat.network.packet.type.PlayerAction;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.user.tracker.Tracker;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Getter
public final class AttributeTracker extends Tracker {
    private static final UUID SPRINT_MODIFIER = UUID.fromString("662A6B8D-DA3E-4C1C-8813-96EA6097278D");

    private final Map<EffectType, Integer> potions = new EnumMap<>(EffectType.class);

    private List<AttributeSnapshot> attributes = new ArrayList<>();
    private Boolean serverSprint;

    public AttributeTracker(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof EntityEffectEvent effect) {

            if (effect.getEntityId() == this.data.getPlayer().getEntityId()) {
                final EffectType type = EffectType.fromKey(effect.getEffect());
                final int amplifier = effect.getAmplifier();

                this.data.getConnectionTracker().confirm(() -> this.potions.put(type, amplifier + 1));
            }
        } else if (event instanceof RemoveEntityEffectEvent effect) {

            if (effect.getEntityId() == this.data.getPlayer().getEntityId()) {
                final EffectType type = EffectType.fromKey(effect.getEffect());

                this.data.getConnectionTracker().confirm(() -> this.potions.remove(type));
            }
        } else if (event instanceof UpdateAttributesEvent update) {

            if (update.getEntityId() == this.data.getPlayer().getEntityId()) {
                this.data.getConnectionTracker().confirm(() -> this.update(update.getAttributes()));
            }
        } else if (event instanceof EntityActionEvent action) {

            if (action.getAction() == PlayerAction.START_SPRINTING || action.getAction() == PlayerAction.STOP_SPRINTING) {
                this.serverSprint = null;
            }
        }
    }

    public boolean allowsGroundSpeed(final boolean sprint, final boolean boosted) {
        if (sprint == boosted) return true;
        if (this.serverSprint == null || this.serverSprint != boosted) return false;

        return !boosted || !this.data.getActionTracker().isSprinting();
    }

    public int getPotionLevel(final EffectType type) {
        return this.potions.getOrDefault(type, 0);
    }

    public boolean hasPotion(final EffectType type) {
        return this.potions.containsKey(type);
    }

    private void update(final List<AttributeSnapshot> attributes) {
        this.attributes = attributes;

        for (final AttributeSnapshot attribute : attributes) {
            if (!attribute.key().equals("movementspeed")) continue;

            this.serverSprint = attribute.modifiers().stream().anyMatch(modifier -> modifier.id().equals(SPRINT_MODIFIER));
        }
    }
}
