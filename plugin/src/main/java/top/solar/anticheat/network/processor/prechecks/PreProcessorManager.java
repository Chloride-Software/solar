package top.solar.anticheat.network.processor.prechecks;

import lombok.Getter;
import top.solar.anticheat.network.processor.prechecks.impl.LargeMoveCheck;
import top.solar.anticheat.network.processor.prechecks.impl.LargeRotationCheck;

@Getter
public enum PreProcessorManager {
    LARGE_MOVE(new LargeMoveCheck()),
    LARGE_ROTATION(new LargeRotationCheck());

    private final PreProcessorCheck prevention;

    PreProcessorManager(final PreProcessorCheck prevention) {
        this.prevention = prevention;
    }
}
