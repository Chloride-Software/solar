package top.solar.anticheat.check.type;

import top.solar.anticheat.movement.update.PositionUpdate;

public interface PositionCheck {
    void handle(final PositionUpdate update);
}
