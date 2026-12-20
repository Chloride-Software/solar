package top.solar.anticheat.alert.alert;

import top.solar.anticheat.alert.alert.impl.ThreadedAlertHandler;
import top.solar.anticheat.util.Factory;

public class AlertHandlerFactory implements Factory<AlertHandler> {
    @Override
    public AlertHandler build() {
        return new ThreadedAlertHandler();
    }
}
