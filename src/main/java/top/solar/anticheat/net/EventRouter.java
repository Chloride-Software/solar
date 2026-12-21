package top.solar.anticheat.net;

import top.solar.anticheat.SolarMain;
import top.solar.anticheat.core.event.AcPacketEvent;
import top.solar.anticheat.core.event.PacketDirection;
import top.solar.anticheat.data.PlayerData;
import top.solar.anticheat.data.PlayerDataManager;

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
