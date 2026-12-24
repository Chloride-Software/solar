package top.solar.anticheat.user.tracker.impl;

import lombok.Getter;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.client.BlockDigEvent;
import top.solar.anticheat.network.packet.client.BlockPlaceEvent;
import top.solar.anticheat.network.packet.client.EntityActionEvent;
import top.solar.anticheat.network.packet.client.FlyingEvent;
import top.solar.anticheat.network.packet.client.UseEntityEvent;
import top.solar.anticheat.network.packet.client.UseItemEvent;
import top.solar.anticheat.network.packet.type.DigAction;
import top.solar.anticheat.network.packet.type.UseAction;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.user.tracker.Tracker;
import top.solar.anticheat.util.player.TickTimer;
import top.solar.anticheat.util.player.TrackerEntity;

@Getter
public final class ActionTracker extends Tracker {
    private final TickTimer attackTimer = new TickTimer(this.data);
    private TrackerEntity target;
    private boolean sprinting, lastSprinting, sneaking, lastSneaking;
    private int hits;
    private boolean slowingHit;

    private boolean blocking, placing, digging;

    public ActionTracker(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof EntityActionEvent) {
            switch (((EntityActionEvent) event).getAction()) {
                case START_SPRINTING: {
                    this.sprinting = true;
                    break;
                }

                case STOP_SPRINTING: {
                    this.sprinting = false;
                    break;
                }

                case START_SNEAKING: {
                    this.sneaking = true;
                    break;
                }

                case STOP_SNEAKING: {
                    this.sneaking = false;
                    break;
                }

                default: {
                    break;
                }
            }
        } else if (event instanceof UseEntityEvent use) {

            if (use.getAction() == UseAction.ATTACK) {
                this.attackTimer.reset();
                ++this.hits;
                this.slowingHit |= this.sprinting || this.hasKnockback();

                this.target = this.data.getEntityTracker().getTrackerMap().get(use.getEntityId());
            }
        } else if (event instanceof BlockPlaceEvent || event instanceof UseItemEvent) {
            if (this.holdingSword()) this.blocking = true;

            this.placing = true;
        } else if (event instanceof BlockDigEvent) {
            final DigAction action = ((BlockDigEvent) event).getAction();

            if (action == DigAction.RELEASE_USE_ITEM) {
                this.blocking = false;
            } else if (action == DigAction.START) {
                this.digging = true;
            } else if (action == DigAction.CANCEL || action == DigAction.FINISH) {
                this.digging = false;
            }
        } else if (event instanceof FlyingEvent) {
            if (!this.holdingSword()) this.blocking = false;
        }
    }

    @Override
    public void handlePost(final AcPacketEvent event) {
        if (event instanceof FlyingEvent) {
            this.lastSneaking = this.sneaking;
            this.lastSprinting = this.sprinting;

            this.placing = false;

            this.hits = 0;
            this.slowingHit = false;
        }
    }

    private boolean hasKnockback() {
        final ItemStack item = this.data.getPlayer().getItemInHand();

        return item != null && item.containsEnchantment(Enchantment.KNOCKBACK);
    }

    private boolean holdingSword() {
        return this.data.getPlayer().getItemInHand().toString().contains("SWORD");
    }
}
