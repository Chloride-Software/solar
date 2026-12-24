package top.solar.anticheat.network;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.EventManager;
import com.github.retrooper.packetevents.event.PacketListenerCommon;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import lombok.RequiredArgsConstructor;
import top.solar.anticheat.network.decoder.PacketTranslator;
import top.solar.anticheat.network.listener.PacketBridge;
import top.solar.anticheat.network.sink.PlayerEventSink;

import java.util.function.Consumer;

@RequiredArgsConstructor
public final class NetworkService {
    private final PlayerEventSink sink;
    private final Consumer<Exception> errorHandler;
    private final PacketTranslator translator = new PacketTranslator();

    private PacketListenerCommon receiveListener;
    private PacketListenerCommon sendListener;

    public void start() {
        if (this.receiveListener != null) {
            return;
        }
        final EventManager eventManager = PacketEvents.getAPI().getEventManager();
        this.receiveListener = eventManager.registerListener(new PacketBridge(PacketListenerPriority.LOW, this.translator, this.sink, this.errorHandler, true, false));
        this.sendListener = eventManager.registerListener(new PacketBridge(PacketListenerPriority.MONITOR, this.translator, this.sink, this.errorHandler, false, true));
    }

    public void stop() {
        if (this.receiveListener == null) {
            return;
        }
        final EventManager eventManager = PacketEvents.getAPI().getEventManager();
        eventManager.unregisterListener(this.receiveListener);
        eventManager.unregisterListener(this.sendListener);
        this.receiveListener = null;
        this.sendListener = null;
    }
}
