package top.solar.anticheat.module.impl;

import lombok.RequiredArgsConstructor;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.command.SubcommandRegistry;
import top.solar.anticheat.event.EventBus;
import top.solar.anticheat.module.Module;
import top.solar.anticheat.server.SolarServer;
import top.solar.anticheat.user.impl.SolarUserRepository;
import top.solar.api.SolarApi;
import top.solar.api.SolarApiAccessor;
import top.solar.api.command.Subcommands;
import top.solar.api.event.Events;
import top.solar.api.server.Server;
import top.solar.api.user.repository.UserRepository;

import java.util.logging.Logger;

@RequiredArgsConstructor
public final class ApiModule implements Module {
    private final Logger logger;

    private SolarApi api;

    @Override
    public void enable() {
        final EventBus events = new EventBus(this.logger);
        final SubcommandRegistry subcommands = new SubcommandRegistry();

        SolarMain.install(Events.class, events);
        SolarMain.install(SubcommandRegistry.class, subcommands);

        this.api = new Api(new SolarServer(), subcommands, new SolarUserRepository(), events);
        SolarApiAccessor.provide(this.api);
    }

    @Override
    public void disable() {
        SolarApiAccessor.revoke();
        this.api = null;
    }

    private record Api(Server server, Subcommands subcommands, UserRepository userRepository,
                       Events events) implements SolarApi {
    }
}
