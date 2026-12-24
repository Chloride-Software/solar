package top.solar.anticheat.check.impl.occludedinteract;

import org.bukkit.GameMode;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockBreakEvent;
import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.PartInfo;
import top.solar.anticheat.check.type.BukkitCheck;
import top.solar.anticheat.network.version.ProtocolSupport;
import top.solar.anticheat.user.PlayerData;

import java.util.List;

@PartInfo(category = Category.OCCLUDED_INTERACT, name = "Surrounded", description = "Prevents breaking blocks that are fully surrounded by other blocks.", support = ProtocolSupport.ALL)
public final class SurroundedPart extends Part implements BukkitCheck {
    private static final List<BlockFace> FACES = List.of(BlockFace.UP, BlockFace.DOWN, BlockFace.NORTH,
            BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST);

    public SurroundedPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final Event event) {
        if (!(event instanceof BlockBreakEvent broken) || !this.data.getOverrides().preventBreakingSurrounded()
                || this.player.getGameMode() == GameMode.CREATIVE) return;

        final Block block = broken.getBlock();
        final boolean invalid = FACES.stream().allMatch(face -> block.getRelative(face).getType().isOccluding());

        if (invalid && this.prevent("block: " + block.getType())) broken.setCancelled(true);
    }
}
