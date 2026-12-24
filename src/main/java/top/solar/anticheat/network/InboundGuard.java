package top.solar.anticheat.network;

import io.netty.channel.Channel;
import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.PacketWrapper;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientInteractEntity;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerBlockPlacement;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerDigging;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientAnimation;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientHeldItemChange;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientUseItem;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.player.PlayerDataManager;
import top.solar.anticheat.player.tracker.impl.MitigationTracker;
import top.solar.anticheat.server.config.Settings;

public final class InboundGuard extends PacketListenerAbstract {
    public InboundGuard() {
        super(PacketListenerPriority.HIGHEST);
    }

    @Override
    public void onPacketReceive(final PacketReceiveEvent event) {
        if (event.isCancelled() || event.getUser() == null || event.getUser().getUUID() == null) return;

        final PlayerData data = SolarMain.get(PlayerDataManager.class).get(event.getUser().getUUID());

        if (data == null || SolarMain.get(Settings.class).isBypassing(data.getPlayer())) return;

        final PacketWrapper<?> wrapper = this.wrap(event);

        if (wrapper == null) return;

        final MitigationTracker mitigation = data.getMitigationTracker();

        if (wrapper instanceof WrapperPlayClientInteractEntity interact
                && interact.getAction() == WrapperPlayClientInteractEntity.InteractAction.ATTACK
                && mitigation.limitAttack()
                || wrapper instanceof WrapperPlayClientPlayerBlockPlacement && mitigation.limitUse()
                || mitigation.delay((Channel) event.getChannel(), wrapper)) {
            event.setCancelled(true);
        }
    }

    private PacketWrapper<?> wrap(final PacketReceiveEvent event) {
        final PacketTypeCommon type = event.getPacketType();

        if (type == PacketType.Play.Client.INTERACT_ENTITY) return new WrapperPlayClientInteractEntity(event);
        if (type == PacketType.Play.Client.PLAYER_BLOCK_PLACEMENT)
            return new WrapperPlayClientPlayerBlockPlacement(event);
        if (type == PacketType.Play.Client.PLAYER_DIGGING) return new WrapperPlayClientPlayerDigging(event);
        if (type == PacketType.Play.Client.ANIMATION) return new WrapperPlayClientAnimation(event);
        if (type == PacketType.Play.Client.HELD_ITEM_CHANGE) return new WrapperPlayClientHeldItemChange(event);
        if (type == PacketType.Play.Client.USE_ITEM) return new WrapperPlayClientUseItem(event);

        return null;
    }
}
