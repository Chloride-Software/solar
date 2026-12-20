package top.solar.anticheat.alert.punish;

import top.solar.anticheat.alert.punish.impl.ProductionPunishmentHandler;
import top.solar.anticheat.alert.punish.impl.TestingPunishmentHandler;
import top.solar.anticheat.util.Factory;

public class PunishmentHandlerFactory implements Factory<PunishmentHandler> {
    private boolean testing;

    public PunishmentHandlerFactory setTesting(final boolean testing) {
        this.testing = testing;

        return this;
    }

    @Override
    public PunishmentHandler build() {
        return this.testing
                ? new TestingPunishmentHandler()
                : new ProductionPunishmentHandler();
    }
}
