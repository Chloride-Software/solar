package top.solar.anticheat.data.tracker.impl;

import lombok.Getter;
import top.solar.anticheat.core.event.AcPacketEvent;
import top.solar.anticheat.core.event.packet.server.AttributeSnapshot;
import top.solar.anticheat.core.event.packet.server.EntityEffectEvent;
import top.solar.anticheat.core.event.packet.server.RemoveEntityEffectEvent;
import top.solar.anticheat.core.event.packet.server.UpdateAttributesEvent;
import top.solar.anticheat.core.event.type.EffectType;
import top.solar.anticheat.data.PlayerData;
import top.solar.anticheat.data.tracker.Tracker;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Getter
public final class AttributeTracker extends Tracker {
    private final Map<EffectType, Integer> potions = new EnumMap<>(EffectType.class);

    private List<AttributeSnapshot> attributes = new ArrayList<>();

    public AttributeTracker(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof EntityEffectEvent) {
            final EntityEffectEvent effect = ((EntityEffectEvent) event);

            if (effect.getEntityId() == this.data.getPlayer().getEntityId()) {
                final EffectType type = EffectType.fromKey(effect.getEffect());
                final int amplifier = effect.getAmplifier();

                this.data.getConnectionTracker().confirm(() -> this.potions.put(type, amplifier + 1));
            }
        } else if (event instanceof RemoveEntityEffectEvent) {
            final RemoveEntityEffectEvent effect = ((RemoveEntityEffectEvent) event);

            if (effect.getEntityId() == this.data.getPlayer().getEntityId()) {
                final EffectType type = EffectType.fromKey(effect.getEffect());

                this.data.getConnectionTracker().confirm(() -> this.potions.remove(type));
            }
        } else if (event instanceof UpdateAttributesEvent) {
            final UpdateAttributesEvent update = ((UpdateAttributesEvent) event);

            if (update.getEntityId() == this.data.getPlayer().getEntityId()) {
                this.data.getConnectionTracker().confirm(() -> this.attributes = update.getAttributes());
            }
        }
    }

    public int getPotionLevel(final EffectType type) {
        return this.potions.getOrDefault(type, 0);
    }

    public boolean hasPotion(final EffectType type) {
        return this.potions.containsKey(type);
    }
}
