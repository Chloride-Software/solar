package top.solar.anticheat.network.sink.impl;

import top.solar.anticheat.SolarMain;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.PacketDirection;
import top.solar.anticheat.network.sink.PlayerEventSink;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.user.PlayerDataManager;

import java.util.UUID;

public final class EventRouter implements PlayerEventSink {
    @Override
    public void accept(final UUID playerId, final AcPacketEvent event) {
        final PlayerData data = SolarMain.get(PlayerDataManager.class).get(playerId);

        if (data == null) {
            return;
        }

        if (event.kind().getDirection() == PacketDirection.CLIENT) {
            data.getIncomingPacketProcessor().handle(event);
        } else {
            data.getOutgoingPacketProcessor().handle(event);
        }
    }
}
