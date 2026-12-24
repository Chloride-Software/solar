package top.solar.anticheat.network.listener;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.player.User;
import top.solar.anticheat.network.decoder.PacketDecoder;
import top.solar.anticheat.network.decoder.PacketTranslator;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.sink.PlayerEventSink;

import java.util.UUID;
import java.util.function.Consumer;

public final class PacketBridge extends PacketListenerAbstract {
    private final PacketTranslator translator;
    private final PlayerEventSink sink;
    private final Consumer<Exception> errorHandler;
    private final boolean receive;
    private final boolean send;

    public PacketBridge(final PacketListenerPriority priority, final PacketTranslator translator, final PlayerEventSink sink, final Consumer<Exception> errorHandler, final boolean receive, final boolean send) {
        super(priority);
        this.translator = translator;
        this.sink = sink;
        this.errorHandler = errorHandler;
        this.receive = receive;
        this.send = send;
    }

    @Override
    public void onPacketReceive(final PacketReceiveEvent event) {
        if (!this.receive) {
            return;
        }
        final PacketDecoder<PacketReceiveEvent> decoder = this.translator.clientDecoder(event.getPacketType());
        if (decoder == null) {
            return;
        }
        final UUID playerId = this.playerId(event.getUser());
        if (playerId == null) {
            return;
        }
        try {
            final AcPacketEvent translated = decoder.decode(event);
            if (translated == null) {
                return;
            }
            this.sink.accept(playerId, translated);
            if (translated.isCancelled()) {
                event.setCancelled(true);
            }
        } catch (final Exception exception) {
            this.errorHandler.accept(exception);
        }
    }

    @Override
    public void onPacketSend(final PacketSendEvent event) {
        if (!this.send || event.isCancelled()) {
            return;
        }
        final PacketDecoder<PacketSendEvent> decoder = this.translator.serverDecoder(event.getPacketType());
        if (decoder == null) {
            return;
        }
        final UUID playerId = this.playerId(event.getUser());
        if (playerId == null) {
            return;
        }
        try {
            final AcPacketEvent translated = decoder.decode(event);
            if (translated == null) {
                return;
            }
            this.sink.accept(playerId, translated);
            if (translated.isCancelled()) {
                event.setCancelled(true);
            }
        } catch (final Exception exception) {
            this.errorHandler.accept(exception);
        }
    }

    private UUID playerId(final User user) {
        return user == null ? null : user.getUUID();
    }
}
