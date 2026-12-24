package top.solar.anticheat.module.impl;

import com.github.retrooper.packetevents.PacketEvents;
import lombok.RequiredArgsConstructor;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.module.Module;
import top.solar.anticheat.network.NetworkService;
import top.solar.anticheat.network.PacketEventsLifecycle;
import top.solar.anticheat.network.listener.BrandListener;
import top.solar.anticheat.network.sink.PlayerEventSink;
import top.solar.anticheat.network.sink.impl.EventRouter;
import top.solar.anticheat.network.sink.impl.LoggingSink;

import java.util.logging.Level;
import java.util.logging.Logger;

@RequiredArgsConstructor
public final class NetworkModule implements Module {
    private final Logger logger;
    private NetworkService networkService;

    @Override
    public void enable() {
        PacketEventsLifecycle.init();

        final PlayerEventSink router = new EventRouter();
        final PlayerEventSink sink;

        if (Boolean.getBoolean("solar.net.debug")) {
            final LoggingSink logging = new LoggingSink(this.logger);

            sink = (playerId, event) -> {
                logging.accept(playerId, event);
                router.accept(playerId, event);
            };
        } else {
            sink = router;
        }

        this.networkService = new NetworkService(sink, exception -> this.logger.log(Level.WARNING, "Failed to process packet", exception));
        this.networkService.start();
        final BrandListener brandListener = new BrandListener();
        SolarMain.install(BrandListener.class, brandListener);
        PacketEvents.getAPI().getEventManager().registerListener(brandListener);
    }

    @Override
    public void disable() {
        if (this.networkService != null) {
            this.networkService.stop();
            this.networkService = null;
        }

        PacketEventsLifecycle.terminate();
    }
}
