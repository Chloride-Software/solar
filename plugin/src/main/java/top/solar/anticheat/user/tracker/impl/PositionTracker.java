package top.solar.anticheat.user.tracker.impl;

import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.EntityType;
import top.solar.anticheat.movement.update.PositionUpdate;
import top.solar.anticheat.network.packet.AcPacketEvent;
import top.solar.anticheat.network.packet.client.FlyingEvent;
import top.solar.anticheat.network.packet.client.TeleportConfirmEvent;
import top.solar.anticheat.network.packet.server.PlayerTeleportEvent;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.user.tracker.Tracker;
import top.solar.anticheat.util.math.MathUtil;
import top.solar.anticheat.util.mcp.AxisAlignedBB;
import top.solar.anticheat.util.mcp.MathHelper;
import top.solar.anticheat.util.player.Teleport;
import top.solar.anticheat.util.player.TickTimer;
import top.solar.anticheat.util.world.BlockUtil;

import java.util.Deque;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.function.Predicate;

@Getter
public final class PositionTracker extends Tracker {
    private static final double FAR_TELEPORT = 32.0D;

    private final Predicate<Double> collision = position -> position % 0.015625D < 1.0E-8D;
    private final Deque<Teleport> teleportQueue = new ConcurrentLinkedDeque<>();
    private final TickTimer ticksSinceTeleport = new TickTimer(this.data);
    private final TickTimer ticksSinceFarTeleport = new TickTimer(this.data);
    private double x, y, z,
            lastX, lastY, lastZ,
            lastLastX, lastLastY, lastLastZ;
    private double deltaX, deltaY, deltaZ, deltaXZ,
            lastDeltaX, lastDeltaZ, lastDeltaY, lastDeltaXZ,
            lastLastDeltaX, lastLastDeltaY, lastLastDeltaZ, lastLastDeltaXZ,
            acceleration, lastAcceleration;
    private int delayedFlyingTicks;
    private boolean onGround, lastOnGround, lastLastOnGround;
    private boolean serverGround, lastServerGround;
    private boolean position, lastPosition, lastLastPosition;
    private Location location, lastLocation, lastLastLocation;
    private boolean water, lastWater;
    private boolean lava, lastLava;
    private boolean web, lastWeb;
    private boolean underBlock, lastUnderBlock;
    private boolean piston, lastPiston;
    private boolean climbable, lastClimbable;
    private boolean slime, lastSlime;
    private boolean soulSand, lastSoulSand;
    private boolean ice, lastIce;
    private boolean wall, lastWall;
    private boolean fucked, lastFucked;
    private boolean unstableBox, lastUnstableBox;
    private float slipperiness;
    private boolean mathCollision;
    private boolean boat;
    private boolean teleported;
    private boolean confirmedTeleport;

    public PositionTracker(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final AcPacketEvent event) {
        if (event instanceof FlyingEvent flying) {

            ++this.delayedFlyingTicks;

            this.lastLastPosition = this.lastPosition;
            this.lastPosition = this.position;
            this.position = flying.isMoving();

            this.lastLastOnGround = this.lastOnGround;
            this.lastOnGround = this.onGround;
            this.onGround = flying.isOnGround();

            this.lastLastX = this.lastX;
            this.lastLastY = this.lastY;
            this.lastLastZ = this.lastZ;

            this.lastX = this.x;
            this.lastY = this.y;
            this.lastZ = this.z;

            if (flying.isMoving()) {
                this.x = flying.getX();
                this.y = flying.getY();
                this.z = flying.getZ();
            }

            this.lastLastLocation = this.lastLocation;
            this.lastLocation = this.location;
            this.location = new Location(this.data.getPlayer().getWorld(), this.x, this.y, this.z);

            this.lastLastDeltaX = this.lastDeltaX;
            this.lastLastDeltaY = this.lastDeltaY;
            this.lastLastDeltaZ = this.lastDeltaZ;

            this.lastDeltaX = this.deltaX;
            this.lastDeltaY = this.deltaY;
            this.lastDeltaZ = this.deltaZ;

            this.deltaX = this.x - this.lastX;
            this.deltaY = this.y - this.lastY;
            this.deltaZ = this.z - this.lastZ;

            this.lastLastDeltaXZ = this.lastDeltaXZ;
            this.lastDeltaXZ = this.deltaXZ;
            this.deltaXZ = MathUtil.hypot(this.deltaX, this.deltaZ);

            this.lastAcceleration = this.acceleration;
            this.acceleration = this.deltaXZ - this.lastDeltaXZ;

            teleport:
            {
                this.teleported = false;

                if (this.data.getVersion().usesTeleportConfirm()) {
                    if (!this.confirmedTeleport) break teleport;

                    this.confirmedTeleport = false;
                    this.teleported = true;
                    this.ticksSinceTeleport.reset();

                    break teleport;
                }

                if (!(flying.isMoving() && flying.isRotating() && !flying.isOnGround())) break teleport;

                if (!this.teleportQueue.isEmpty()) {
                    final Teleport teleport = this.teleportQueue.peek();

                    final boolean x = teleport.relativeX()
                            ? Math.abs((this.lastX + teleport.x()) - this.x) < 1.0E-12
                            : teleport.x() == this.x;

                    final boolean y = teleport.relativeY()
                            ? Math.abs((this.lastY + teleport.y()) - this.y) < 1.0E-12
                            : teleport.y() == this.y;

                    final boolean z = teleport.relativeZ()
                            ? Math.abs((this.lastZ + teleport.z()) - this.z) < 1.0E-12
                            : teleport.z() == this.z;

                    if (x && y && z) {
                        this.teleported = true;
                        this.ticksSinceTeleport.reset();

                        this.data.setTicks(this.data.getTicks() - 1);

                        this.teleportQueue.removeFirst();
                    }
                }
            }

            if (this.teleported && (this.deltaXZ > FAR_TELEPORT || this.lastLocation != null
                    && !this.location.getWorld().equals(this.lastLocation.getWorld()))) {
                this.ticksSinceFarTeleport.reset();
            }

            this.handleCollisions();

            this.data.setPositionUpdate(new PositionUpdate(this.x, this.y, this.z, this.lastX, this.lastY, this.lastZ,
                    this.deltaX, this.deltaY, this.deltaZ, this.lastDeltaX, this.lastDeltaY, this.lastDeltaZ,
                    this.onGround, this.lastOnGround, this.position, this.lastPosition));
        } else if (event instanceof PlayerTeleportEvent teleport) {
            final Teleport entry = new Teleport(teleport.getX(), teleport.getY(), teleport.getZ(),
                    teleport.isRelativeX(), teleport.isRelativeY(), teleport.isRelativeZ(), teleport.getTeleportId());

            if (this.data.getVersion().usesTeleportConfirm()) {
                this.teleportQueue.add(entry);
            } else {
                this.data.getConnectionTracker().confirm(() -> this.teleportQueue.add(entry));
            }
        } else if (event instanceof TeleportConfirmEvent) {
            final Teleport head = this.teleportQueue.peek();

            if (head != null && head.teleportId() == ((TeleportConfirmEvent) event).getTeleportId()) {
                this.teleportQueue.removeFirst();
                this.confirmedTeleport = true;
            }
        }
    }

    @Override
    public void handlePost(final AcPacketEvent event) {
        if (event instanceof FlyingEvent && ((FlyingEvent) event).isMoving()) {
            this.delayedFlyingTicks = 0;
        }
    }

    private void handleCollisions() {
        this.reset();

        final AxisAlignedBB boundingBox = new AxisAlignedBB(
                this.x - 0.3F, this.y, this.z - 0.3F,
                this.x + 0.3F, this.y + 1.8F, this.z + 0.3F
        );

        this.mathCollision = this.collision.test(boundingBox.minX) || this.collision.test(boundingBox.minZ)
                || this.collision.test(boundingBox.maxX) || this.collision.test(boundingBox.maxZ);

        final int minX = MathHelper.floor_double(boundingBox.minX - 1.0);
        final int maxX = MathHelper.floor_double(boundingBox.maxX + 1.0);
        final int minY = MathHelper.floor_double(boundingBox.minY - 1);
        final int maxY = MathHelper.floor_double(boundingBox.maxY + 1.0);
        final int minZ = MathHelper.floor_double(boundingBox.minZ - 1.0);
        final int maxZ = MathHelper.floor_double(boundingBox.maxZ + 1.0);

        for (int blockX = minX; blockX <= maxX; ++blockX) {
            for (int blockY = minY; blockY <= maxY; ++blockY) {
                for (int blockZ = minZ; blockZ <= maxZ; ++blockZ) {
                    final Block block = BlockUtil.getBlockAsync(new Location(data.getPlayer().getWorld(), blockX, blockY, blockZ));

                    if (block == null) continue;

                    final Material material = block.getType();
                    final String name = material.name();

                    this.water |= material == Material.WATER || material == Material.STATIONARY_WATER;
                    this.lava |= material == Material.LAVA || material == Material.STATIONARY_LAVA;
                    this.web |= material == Material.WEB;
                    this.piston |= material == Material.PISTON_BASE || material == Material.PISTON_EXTENSION
                            || material == Material.PISTON_MOVING_PIECE || material == Material.PISTON_STICKY_BASE;
                    this.unstableBox |= name.equals("CHEST") || name.equals("TRAPPED_CHEST") || name.equals("ANVIL");
                    this.fucked |= name.contains("STAIR") || name.contains("PATH") || name.contains("SNOW") || name.contains("SLAB")
                            || name.contains("STEP") || name.contains("CARPET") || name.contains("CHEST") || name.contains("DOOR")
                            || name.contains("ENDER") || name.contains("SLIME") || name.contains("LILY") || name.contains("COMPARATOR")
                            || name.contains("REPEATER") || name.contains("FENCE") || name.contains("BREWING") || name.contains("SKULL")
                            || name.contains("HEAD");

                    if (blockY >= Math.floor(boundingBox.maxY)) {
                        this.underBlock |= material != Material.AIR && !BlockUtil.isLiquid(material);
                    }

                    if (blockY <= boundingBox.minY) {
                        this.serverGround |= material != Material.AIR && !BlockUtil.isLiquid(material);
                    }

                    if (material != Material.AIR && !BlockUtil.isLiquid(material)) {
                        final int floor = (int) Math.floor(this.y);
                        final int ceiling = floor + 2;

                        final Location location = block.getLocation();

                        this.wall |= location.getBlockY() >= floor && location.getBlockY() <= ceiling;
                    }
                }
            }
        }

        try {
            this.boat = this.data.getPlayer().getNearbyEntities(2, 2, 2)
                    .stream().anyMatch(entity -> entity.getType() == EntityType.BOAT);
        } catch (final Exception ignored) {
        }

        climbable:
        {
            final Block block = BlockUtil.getBlockAsync(new Location(data.getPlayer().getWorld(),
                    this.location.getBlockX(), this.location.getBlockY(), this.location.getBlockZ())
            );

            if (block == null) break climbable;

            final Material material = block.getType();

            this.lastClimbable = this.climbable;
            this.climbable = material == Material.LADDER || material == Material.VINE;
        }

        below:
        {
            final Block blockBelow = BlockUtil.getBlockAsync(new Location(
                    data.getPlayer().getWorld(),
                    Math.floor(x), Math.floor(y - 1), Math.floor(z)
            ));

            if (blockBelow == null) break below;

            final Material material = blockBelow.getType();

            this.slime |= material == Material.SLIME_BLOCK;
            this.soulSand |= material == Material.SOUL_SAND;
            this.ice |= material == Material.ICE || material == Material.PACKED_ICE;
        }

        {
            final Block blockBelow = BlockUtil.getBlockAsync(new Location(
                    data.getPlayer().getWorld(),
                    Math.floor(this.lastX), Math.floor(this.lastY - 1), Math.floor(this.lastZ)
            ));

            this.slipperiness = blockBelow == null ? 0.6F : this.getSlipperinessFromMaterial(blockBelow.getType());
        }
    }

    private void reset() {
        this.boat = false;

        this.lastWater = water;
        this.water = false;

        this.lastLava = lava;
        this.lava = false;

        this.lastWeb = web;
        this.web = false;

        this.lastUnderBlock = underBlock;
        this.underBlock = false;

        this.lastPiston = piston;
        this.piston = false;

        this.lastSlime = slime;
        this.slime = false;

        this.lastSoulSand = this.soulSand;
        this.soulSand = false;

        this.lastIce = this.ice;
        this.ice = false;

        this.lastWall = this.wall;
        this.wall = false;

        this.lastFucked = this.fucked;
        this.fucked = false;

        this.lastUnstableBox = this.unstableBox;
        this.unstableBox = false;

        this.lastServerGround = this.serverGround;
        this.serverGround = false;
    }

    private float getSlipperinessFromMaterial(final Material material) {
        switch (material) {
            case SLIME_BLOCK:
                return 0.8F;
            case ICE:
            case PACKED_ICE:
                return 0.98F;
            default:
                return 0.6F;
        }
    }
}
