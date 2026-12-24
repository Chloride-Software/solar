package top.solar.anticheat.check.impl.movement;

import org.bukkit.Material;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.PartInfo;
import top.solar.anticheat.check.type.BukkitCheck;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.client.BlockDigEvent;
import top.solar.anticheat.network.packet.client.BlockPlaceEvent;
import top.solar.anticheat.network.packet.client.FlyingEvent;
import top.solar.anticheat.network.packet.client.HeldItemEvent;
import top.solar.anticheat.network.packet.client.UseItemEvent;
import top.solar.anticheat.network.packet.type.DigAction;
import top.solar.anticheat.network.packet.type.EffectType;
import top.solar.anticheat.network.packet.type.Face;
import top.solar.anticheat.network.version.ProtocolSupport;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.user.exempt.ExemptType;

@PartInfo(category = Category.MOVEMENT, name = "NoSlowdown", description = "Prevents eating and blocking at full speed.", support = ProtocolSupport.ALL)
public final class NoSlowdownPart extends Part implements PacketCheck, BukkitCheck {
    private boolean usingItem;
    private int fastTicks;
    private volatile boolean invalid;

    public NoSlowdownPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof FlyingEvent) {
            this.fastTicks = this.usingItem && this.isFast() ? this.fastTicks + 1 : 0;
            this.invalid = this.fastTicks > 5;
        } else if (event instanceof BlockPlaceEvent place) {
            if (place.getFace() == Face.OTHER) this.usingItem = this.isHoldingUsable();
        } else if (event instanceof UseItemEvent) {
            this.usingItem = this.isHoldingUsable();
        } else if (event instanceof HeldItemEvent) {
            this.usingItem = false;
        } else if (event instanceof BlockDigEvent dig) {
            if (dig.getAction() == DigAction.RELEASE_USE_ITEM) this.usingItem = false;
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void handle(final Event event) {
        if (!this.invalid || !this.data.getOverrides().preventNoSlowdown()) return;

        if (event instanceof PlayerItemConsumeEvent consume) {
            if (this.prevent("consume")) consume.setCancelled(true);
        } else if (event instanceof EntityDamageByEntityEvent damage
                && damage.isApplicable(EntityDamageEvent.DamageModifier.BLOCKING)) {
            if (this.prevent("block")) damage.setDamage(EntityDamageEvent.DamageModifier.BLOCKING, 0.0D);
        }
    }

    private boolean isFast() {
        final double limit = this.data.getActionTracker().isSneaking() ? 0.1D
                : 0.18D + this.data.getAttributeTracker().getPotionLevel(EffectType.SPEED) * 0.04D;

        return !this.isExempt(ExemptType.ICE, ExemptType.SLIME)
                && this.data.getPositionTracker().isOnGround()
                && this.data.getPositionTracker().isLastOnGround()
                && this.data.getVelocityTracker().getTicksSinceVelocity() > 20
                && this.data.getPositionTracker().getDeltaXZ() > limit;
    }

    private boolean isHoldingUsable() {
        final Material material = this.player.getItemInHand().getType();
        final String name = material.name();

        return material.isEdible() || name.endsWith("_SWORD") || name.equals("BOW") || name.equals("POTION");
    }
}
