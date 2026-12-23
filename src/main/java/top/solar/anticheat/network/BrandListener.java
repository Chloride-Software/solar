package top.solar.anticheat.network;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.event.UserDisconnectEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.configuration.client.WrapperConfigClientPluginMessage;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPluginMessage;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class BrandListener extends PacketListenerAbstract {
    private static final int MAX_LENGTH = 64;

    private final Map<UUID, String> brands = new ConcurrentHashMap<>();

    public String getBrand(final UUID uuid) {
        return this.brands.getOrDefault(uuid, "Unknown");
    }

    @Override
    public void onPacketReceive(final PacketReceiveEvent event) {
        final UUID uuid = event.getUser().getUUID();

        if (uuid == null) return;

        if (event.getPacketType() == PacketType.Play.Client.PLUGIN_MESSAGE) {
            final WrapperPlayClientPluginMessage wrapper = new WrapperPlayClientPluginMessage(event);
            this.read(uuid, wrapper.getChannelName(), wrapper.getData());
        } else if (event.getPacketType() == PacketType.Configuration.Client.PLUGIN_MESSAGE) {
            final WrapperConfigClientPluginMessage wrapper = new WrapperConfigClientPluginMessage(event);
            this.read(uuid, wrapper.getChannelName(), wrapper.getData());
        }
    }

    @Override
    public void onUserDisconnect(final UserDisconnectEvent event) {
        final UUID uuid = event.getUser().getUUID();

        if (uuid != null) this.brands.remove(uuid);
    }

    private void read(final UUID uuid, final String channel, final byte[] data) {
        if (!channel.equals("MC|Brand") && !channel.equals("minecraft:brand")) return;

        // The payload is a VarInt length followed by the UTF-8 string
        int offset = 0;
        while (offset < data.length && (data[offset++] & 0x80) != 0) ;

        final String brand = new String(data, offset, data.length - offset, StandardCharsets.UTF_8)
                .replaceAll("[\\p{Cntrl}\u00a7]", "");

        this.brands.put(uuid, brand.substring(0, Math.min(brand.length(), MAX_LENGTH)));
    }
}
