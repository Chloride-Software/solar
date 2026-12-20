package top.solar.anticheat.check.impl.protocol;

import ac.artemis.packet.spigot.wrappers.GPacket;
import ac.artemis.packet.wrapper.client.PacketPlayClientFlying;
import ac.artemis.packet.wrapper.client.PacketPlayClientUseEntity;
import top.solar.anticheat.check.Check;
import top.solar.anticheat.check.api.annotations.CheckManifest;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.data.PlayerData;

@CheckManifest(name = "Protocol", type = "D", description = "Detects post use entity.")
public final class ProtocolD extends Check implements PacketCheck {
    public long lastFlying, lastPacket;
    public double buffer = 0.0;
    private boolean sent = false;

    public ProtocolD(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final GPacket packet) {
        if (packet instanceof PacketPlayClientFlying) {
            final long now = packet.getTimestamp();
            final long delay = now - this.lastPacket;

            if (this.sent) {
                if (delay > 40L && delay < 100L) {
                    this.buffer += 0.25;

                    if (this.buffer > 0.5) {
                        this.fail();
                    }
                } else {
                    this.buffer = Math.max(this.buffer - 0.025, 0);
                }

                this.sent = false;
            }

            this.lastFlying = now;
        } else if (packet instanceof PacketPlayClientUseEntity) {
            final long now = packet.getTimestamp();
            final long delay = now - this.lastFlying;

            if (delay < 10L) {
                this.lastPacket = now;
                this.sent = true;
            } else {
                this.buffer = Math.max(this.buffer - 0.025, 0.0);
            }
        }
    }
}
