package top.solar.api.event;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(fluent = true)
public abstract class CancellableSolarEvent extends SolarApiEvent {
    private boolean cancelled;
}
