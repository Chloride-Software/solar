package top.solar.anticheat.movement.collision.impl;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.manager.server.ServerVersion;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import top.solar.anticheat.movement.collision.Box;
import top.solar.anticheat.movement.collision.CollisionWorld;
import top.solar.anticheat.movement.collision.shape.BlockShapes;
import top.solar.anticheat.movement.collision.shape.BlockView;
import top.solar.anticheat.util.mcp.MathHelper;
import top.solar.anticheat.util.world.BlockUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
public final class BukkitCollisionWorld implements CollisionWorld, BlockView {
    private static final BlockShapes SHAPES = BlockShapes.load();
    private static final double EDGE = 0.001D;

    private final boolean legacyIds = PacketEvents.getAPI().getServerManager().getVersion().isOlderThan(ServerVersion.V_1_13);
    private final World world;
    private final Map<Location, List<Box>> cache = new HashMap<>();
    private final Map<Location, String> names = new HashMap<>();

    public BukkitCollisionWorld(final World world) {
        this.world = world;
    }

    @Override
    public List<Box> boxes(final Box area) {
        final List<Box> boxes = new ArrayList<>();

        for (int x = MathHelper.floor_double(area.minX()); x <= MathHelper.floor_double(area.maxX()); ++x) {
            for (int y = MathHelper.floor_double(area.minY()) - 1; y <= MathHelper.floor_double(area.maxY()); ++y) {
                for (int z = MathHelper.floor_double(area.minZ()); z <= MathHelper.floor_double(area.maxZ()); ++z) {
                    for (final Box box : this.cache.computeIfAbsent(new Location(this.world, x, y, z), this::shape)) {
                        if (box.intersects(area)) boxes.add(box);
                    }
                }
            }
        }

        return boxes;
    }

    @Override
    public float slipperiness(final double x, final double y, final double z) {
        final String name = this.name(MathHelper.floor_double(x), MathHelper.floor_double(y) - 1, MathHelper.floor_double(z));
        if (name.equals("SLIME_BLOCK")) return 0.8F;

        return name.equals("ICE") || name.equals("PACKED_ICE") ? 0.98F : 0.6F;
    }

    @Override
    public int soulSand(final Box box) {
        final int y = MathHelper.floor_double(box.minY() + EDGE);
        int count = 0;

        for (int x = MathHelper.floor_double(box.minX() + EDGE); x <= MathHelper.floor_double(box.maxX() - EDGE); ++x) {
            for (int z = MathHelper.floor_double(box.minZ() + EDGE); z <= MathHelper.floor_double(box.maxZ() - EDGE); ++z) {
                if (this.name(x, y, z).equals("SOUL_SAND")) ++count;
            }
        }

        return count;
    }

    @Override
    public boolean isLoaded(final double x, final double z) {
        return this.world.isChunkLoaded(MathHelper.floor_double(x) >> 4, MathHelper.floor_double(z) >> 4);
    }

    @Override
    @SuppressWarnings("deprecation")
    public int id(final int x, final int y, final int z) {
        final Block block = BlockUtil.getBlockAsync(new Location(this.world, x, y, z));

        return block == null ? 0 : block.getTypeId();
    }

    @Override
    @SuppressWarnings("deprecation")
    public int data(final int x, final int y, final int z) {
        final Block block = BlockUtil.getBlockAsync(new Location(this.world, x, y, z));

        return block == null ? 0 : block.getData();
    }

    private String name(final int x, final int y, final int z) {
        return this.names.computeIfAbsent(new Location(this.world, x, y, z), location -> {
            final Block block = BlockUtil.getBlockAsync(location);

            return block == null ? "AIR" : block.getType().name();
        });
    }

    private List<Box> shape(final Location location) {
        final int x = location.getBlockX(), y = location.getBlockY(), z = location.getBlockZ();
        if (!this.legacyIds || !SHAPES.contains(this.id(x, y, z))) return this.approximate(location);

        return SHAPES.resolve(this, x, y, z).stream().map(box -> box.offset(x, y, z)).toList();
    }

    @SuppressWarnings("deprecation")
    private List<Box> approximate(final Location location) {
        final Block block = BlockUtil.getBlockAsync(location);
        if (block == null) return List.of();

        final Material material = block.getType();
        final String name = material.name();
        final double x = location.getBlockX(), y = location.getBlockY(), z = location.getBlockZ();

        if (name.equals("CARPET")) return this.cube(x, y, z, 0.0D, 0.0625D);
        if (name.equals("SNOW")) {
            final int layers = block.getData() & 7;
            return layers == 0 ? List.of() : this.cube(x, y, z, 0.0D, layers * 0.125D);
        }
        if (!material.isSolid() || name.contains("SIGN") || name.contains("PLATE") || name.contains("BANNER")) {
            return List.of();
        }
        if ((name.contains("STEP") || name.contains("SLAB")) && !name.contains("DOUBLE")) {
            final boolean top = (block.getData() & 8) != 0;
            return this.cube(x, y, z, top ? 0.5D : 0.0D, top ? 1.0D : 0.5D);
        }
        if (name.contains("FENCE") || name.equals("COBBLE_WALL")) return this.cube(x, y, z, 0.0D, 1.5D);
        if (name.equals("SOUL_SAND")) return this.cube(x, y, z, 0.0D, 0.875D);

        return this.cube(x, y, z, 0.0D, 1.0D);
    }

    private List<Box> cube(final double x, final double y, final double z, final double bottom, final double top) {
        return List.of(new Box(x, y + bottom, z, x + 1.0D, y + top, z + 1.0D));
    }
}
