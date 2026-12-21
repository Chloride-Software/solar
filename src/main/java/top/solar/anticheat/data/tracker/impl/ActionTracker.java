package top.solar.anticheat.data.tracker.impl;

import lombok.Getter;
import top.solar.anticheat.core.event.AcPacketEvent;
import top.solar.anticheat.core.event.packet.client.BlockDigEvent;
import top.solar.anticheat.core.event.packet.client.BlockPlaceEvent;
import top.solar.anticheat.core.event.packet.client.EntityActionEvent;
import top.solar.anticheat.core.event.packet.client.FlyingEvent;
import top.solar.anticheat.core.event.packet.client.UseEntityEvent;
import top.solar.anticheat.core.event.packet.client.UseItemEvent;
import top.solar.anticheat.core.event.type.DigAction;
import top.solar.anticheat.core.event.type.UseAction;
import top.solar.anticheat.data.PlayerData;
import top.solar.anticheat.data.tracker.Tracker;
import top.solar.anticheat.util.player.TickTimer;
import top.solar.anticheat.util.player.TrackerEntity;

@Getter
public final class ActionTracker extends Tracker {
    private final TickTimer attackTimer = new TickTimer(this.data);
    private TrackerEntity target;
    private boolean sprinting, lastSprinting, sneaking, lastSneaking;
    private int hits;

    private boolean blocking, placing;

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
        } else if (event instanceof UseEntityEvent) {
            final UseEntityEvent use = ((UseEntityEvent) event);

            if (use.getAction() == UseAction.ATTACK) {
                this.attackTimer.reset();
                ++this.hits;

                this.target = this.data.getEntityTracker().getTrackerMap().get(use.getEntityId());
            }
        } else if (event instanceof BlockPlaceEvent || event instanceof UseItemEvent) {
            if (this.holdingSword()) this.blocking = true;

            this.placing = true;
        } else if (event instanceof BlockDigEvent) {
            if (((BlockDigEvent) event).getAction() == DigAction.RELEASE_USE_ITEM) {
                this.blocking = false;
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
        }
    }

    private boolean holdingSword() {
        return this.data.getPlayer().getItemInHand().toString().contains("SWORD");
    }
}
