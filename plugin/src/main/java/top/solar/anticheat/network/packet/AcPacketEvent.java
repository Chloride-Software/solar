package top.solar.anticheat.network.packet;

import lombok.Getter;

public abstract class AcPacketEvent {
    @Getter
    private final long timestamp = System.currentTimeMillis();

    @Getter
    private final long nanoTime = System.nanoTime();

    @Getter
    private boolean cancelled;

    public abstract EventKind kind();

    public void cancel() {
        this.cancelled = true;
    }
}
