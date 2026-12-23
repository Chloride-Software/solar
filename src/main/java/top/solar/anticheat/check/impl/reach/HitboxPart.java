package top.solar.anticheat.check.impl.reach;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.api.annotations.PartInfo;
import top.solar.anticheat.check.type.PacketCheck;
import top.solar.anticheat.network.event.AcPacketEvent;
import top.solar.anticheat.network.event.packet.client.FlyingEvent;
import top.solar.anticheat.network.event.packet.client.UseEntityEvent;
import top.solar.anticheat.network.event.type.UseAction;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.player.exempt.ExemptType;
import top.solar.anticheat.util.mcp.AxisAlignedBB;
import top.solar.anticheat.util.mcp.MathHelper;
import top.solar.anticheat.util.mcp.MovingObjectPosition;
import top.solar.anticheat.util.mcp.Vec3;
import top.solar.anticheat.util.player.TrackerEntity;

@PartInfo(category = Category.REACH, name = "Hitbox", description = "Detects any reach or hitbox modifications.")
public final class HitboxPart extends Part implements PacketCheck {
    private static final boolean[] BOOLEANS = {true, false};

    private TrackerEntity target;

    public HitboxPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof FlyingEvent && this.target != null) {
            boolean intersection = false;

            final double targetX = this.target.getPosX();
            final double targetY = this.target.getPosY();
            final double targetZ = this.target.getPosZ();

            AxisAlignedBB boundingBox = new AxisAlignedBB(
                    targetX - 0.4F, targetY - 0.1F, targetZ - 0.4F,
                    targetX + 0.4F, targetY + 1.9F, targetZ + 0.4F
            );

            if (this.isExempt(ExemptType.SLOW)) boundingBox = boundingBox.expand(0.03, 0.03, 0.03);

            for (final boolean rotation : BOOLEANS) {
                for (final boolean sneak : BOOLEANS) {
                    final float yaw = rotation
                            ? this.data.getRotationTracker().getYaw()
                            : this.data.getRotationTracker().getLastYaw();
                    final float pitch = this.data.getRotationTracker().getPitch();

                    final MovingObjectPosition result = this.rayCast(yaw, pitch, sneak, boundingBox);

                    intersection |= result != null && result.hitVec != null;
                }
            }

            final Player targetPlayer = this.target.getUuid() == null ? null : Bukkit.getPlayer(this.target.getUuid());

            final boolean exempt = this.data.getPlayer().getGameMode() == GameMode.CREATIVE
                    || targetPlayer == null
                    || targetPlayer.isInsideVehicle()
                    || targetPlayer.isSleeping();

            if (!intersection && !exempt) {
                if (this.buffer.increase() > 2) {
                    this.fail();
                }
            } else {
                this.buffer.decreaseBy(0.01D);
            }

            this.target = null;
        } else if (event instanceof UseEntityEvent use) {

            if (use.getAction() == UseAction.ATTACK) {
                final TrackerEntity entity = this.data.getEntityTracker().getTrackerMap()
                        .get(use.getEntityId());

                this.target = entity != null && entity.isConfirmed() ? entity : null;
            }
        }
    }

    private MovingObjectPosition rayCast(final float yaw, final float pitch, final boolean sneak, final AxisAlignedBB bb) {
        final Location position = this.data.getPositionTracker().getLastLocation();

        final double lastX = position.getX();
        final double lastY = position.getY();
        final double lastZ = position.getZ();

        final Vec3 vec3 = new Vec3(lastX, lastY + this.getEyeHeight(sneak), lastZ);
        final Vec3 vec31 = this.getVectorForRotation(pitch, yaw);
        final Vec3 vec32 = vec3.add(new Vec3(vec31.xCoord() * 3.0D, vec31.yCoord() * 3.0D, vec31.zCoord() * 3.0D));

        return bb.calculateIntercept(vec3, vec32);
    }

    private Vec3 getVectorForRotation(final float pitch, final float yaw) {
        final float f = MathHelper.cos(-yaw * 0.017453292F - (float) Math.PI);
        final float f1 = MathHelper.sin(-yaw * 0.017453292F - (float) Math.PI);
        final float f2 = -MathHelper.cos(-pitch * 0.017453292F);
        final float f3 = MathHelper.sin(-pitch * 0.017453292F);

        return new Vec3(f1 * f2, f3, f * f2);
    }

    public float getEyeHeight(final boolean sneak) {
        float f2 = 1.62F;

        if (this.data.getPlayer().isSleeping()) {
            f2 = 0.2F;
        }

        if (sneak) {
            f2 -= 0.08F;
        }

        return f2;
    }
}
