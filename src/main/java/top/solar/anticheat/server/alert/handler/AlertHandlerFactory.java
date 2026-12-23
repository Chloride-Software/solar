package top.solar.anticheat.server.alert.handler;

import top.solar.anticheat.server.alert.handler.impl.ThreadedAlertHandler;
import top.solar.anticheat.util.Factory;

public class AlertHandlerFactory implements Factory<AlertHandler> {
    @Override
    public AlertHandler build() {
        return new ThreadedAlertHandler();
    }
}
