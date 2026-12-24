package top.solar.api;

import top.solar.api.command.Subcommands;
import top.solar.api.event.Events;
import top.solar.api.server.Server;
import top.solar.api.user.repository.UserRepository;

/**
 * Entry point of the API, obtained through {@link SolarApiAccessor#access()}.
 */
public interface SolarApi {
    Server server();

    Subcommands subcommands();

    UserRepository userRepository();

    Events events();
}
