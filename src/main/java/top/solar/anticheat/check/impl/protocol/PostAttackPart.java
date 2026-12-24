package top.solar.anticheat.check.impl.protocol;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.api.annotations.PartInfo;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.network.version.ProtocolSupport;
import top.solar.anticheat.network.event.packet.client.FlyingEvent;
import top.solar.anticheat.network.event.packet.client.UseEntityEvent;

@PartInfo(category = Category.INVALID_PROTOCOL, name = "PostAttack", description = "Detects post use entity.", timeBased = true)
public final class PostAttackPart extends Part implements PacketCheck {
    public long lastFlying, lastPacket;
    public double buffer = 0.0;
    private boolean sent = false;

    public PostAttackPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof FlyingEvent) {
            final long now = event.getTimestamp();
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
        } else if (event instanceof UseEntityEvent) {
            final long now = event.getTimestamp();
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
