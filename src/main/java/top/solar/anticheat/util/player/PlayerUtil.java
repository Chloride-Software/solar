package top.solar.anticheat.util.player;

import lombok.experimental.UtilityClass;
import top.solar.anticheat.core.event.packet.server.AttributeSnapshot;
import top.solar.anticheat.core.event.type.EffectType;
import top.solar.anticheat.data.PlayerData;

@UtilityClass
public final class PlayerUtil {
    public float getAttributeSpeed(PlayerData data, boolean sprinting) {
        double attributeSpeed = 0.1F;

        for (final AttributeSnapshot attribute : data.getAttributeTracker().getAttributes()) {
            if (attribute.getKey().equals("movementspeed")) {
                attributeSpeed = attribute.getBase();
            }
        }

        if (sprinting) {
            attributeSpeed += attributeSpeed * 0.30000001192092896D;
        }

        if (data.getAttributeTracker().getPotionLevel(EffectType.SPEED) > 0) {
            attributeSpeed += data.getAttributeTracker()
                    .getPotionLevel(EffectType.SPEED) * 0.20000000298023224D * attributeSpeed;
        }

        if (data.getAttributeTracker().getPotionLevel(EffectType.SLOWNESS) > 0) {
            attributeSpeed += data.getAttributeTracker()
                    .getPotionLevel(EffectType.SLOWNESS) * -0.15000000596046448D * attributeSpeed;
        }

        return (float) attributeSpeed;
    }
}
