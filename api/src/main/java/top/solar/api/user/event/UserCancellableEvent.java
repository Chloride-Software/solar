package top.solar.api.user.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import top.solar.api.event.CancellableSolarEvent;
import top.solar.api.user.User;

@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public abstract class UserCancellableEvent extends CancellableSolarEvent {
    private final User user;
}
