package top.solar.anticheat.movement.emulation;

import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import top.solar.anticheat.util.mcp.MathHelper;
import top.solar.anticheat.util.world.BlockUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Shapes are approximated from the material. Stairs, panes, doors and similar count as full cubes.
 * Create one per tick so that block lookups are cached but never stale.
 */
@Getter
public final class BukkitCollisionWorld implements CollisionWorld {
    private final World world;
    private final Map<Location, List<Box>> cache = new HashMap<>();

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
        final Block block = BlockUtil.getBlockAsync(new Location(this.world, Math.floor(x), Math.floor(y) - 1, Math.floor(z)));
        if (block == null) return 0.6F;

        final String name = block.getType().name();
        if (name.equals("SLIME_BLOCK")) return 0.8F;

        return name.equals("ICE") || name.equals("PACKED_ICE") ? 0.98F : 0.6F;
    }

    @Override
    public boolean isLoaded(final double x, final double z) {
        return this.world.isChunkLoaded(MathHelper.floor_double(x) >> 4, MathHelper.floor_double(z) >> 4);
    }

    @SuppressWarnings("deprecation")
    private List<Box> shape(final Location location) {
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
