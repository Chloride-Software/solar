package top.solar.api.server;

import top.solar.api.server.profiler.Monitor;

public interface Server {
    Monitor monitor();

    /**
     * Reloads config.yml and checks.yml, on the next tick if called off the main thread.
     */
    void reloadConfig();
}
