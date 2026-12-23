package top.solar.anticheat.player.tracker.impl;

import lombok.Getter;
import org.bukkit.util.Vector;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.network.event.packet.client.FlyingEvent;
import top.solar.anticheat.network.event.packet.server.EntityVelocityEvent;
import top.solar.anticheat.network.event.packet.server.ExplosionEvent;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.player.tracker.Tracker;
import top.solar.anticheat.util.type.Motion;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@Getter
public final class VelocityTracker extends Tracker {
    // TODO: 8/27/23 use tick timers I forgot to use themn

    private final List<Consumer<Motion>> actions = new ArrayList<>();
    private Vector velocity = new Vector(), lastVelocity = new Vector();
    private int ticks, ticksSinceVelocity, maxVelocityTicks, velocityTicks;
    private boolean lastTickVelocity;
    private Vector explosion = new Vector();
    private volatile Origin origin;
    private int ticksSinceExplosion, maxExplosionTicks, explosionTicks;

    public VelocityTracker(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof EntityVelocityEvent packet) {

            if (packet.getEntityId() == this.data.getPlayer().getEntityId()) {
                final Vector velocity = new Vector(packet.getX(), packet.getY(), packet.getZ());

                this.data.getConnectionTracker().confirm(() -> {
                    this.velocity = velocity;
                    final PositionTracker position = this.data.getPositionTracker();
                    this.origin = new Origin(position.getX(), position.getY(), position.getZ(),
                            velocity.getX(), velocity.getY(), velocity.getZ(), position.isOnGround());
                    this.ticksSinceVelocity = 0;

                    this.velocityTicks = this.ticks;
                    this.maxVelocityTicks = (int) (((velocity.getX() + velocity.getY() + velocity.getZ()) / 2 + 2) * 10);

                    this.actions.add(motion -> motion.set(velocity));
                });
            }
        } else if (event instanceof ExplosionEvent packet) {

            final Vector explosion = new Vector(packet.getMotionX(), packet.getMotionY(), packet.getMotionZ());

            this.data.getConnectionTracker().confirm(() -> {
                this.explosion = explosion;
                this.ticksSinceExplosion = 0;

                this.explosionTicks = this.ticks;
                this.maxExplosionTicks = (int) (((explosion.getX() + explosion.getY() + explosion.getZ()) / 2 + 2) * 10);

                this.actions.add(motion -> motion.add(explosion));
            });
        } else if (event instanceof FlyingEvent) {
            ++this.ticks;
            ++this.ticksSinceVelocity;
            ++this.ticksSinceExplosion;
        }
    }

    @Override
    public void handlePost(final AcPacketEvent event) {
        if (event instanceof FlyingEvent) {
            this.actions.clear();

            this.lastVelocity = this.velocity;
            this.lastTickVelocity = this.ticksSinceExplosion == 1 || this.ticksSinceVelocity == 1;
        }
    }

    public boolean isTakingVelocity() {
        return Math.abs(this.ticks - this.velocityTicks) < this.maxVelocityTicks
                || Math.abs(this.ticks - this.explosionTicks) < this.maxExplosionTicks;
    }

    public Vector cloneVector(final Vector vector) {
        return new Vector(vector.getX(), vector.getY(), vector.getZ());
    }

    public record Origin(double x, double y, double z, double motionX, double motionY, double motionZ,
                         boolean onGround) {
    }
}
