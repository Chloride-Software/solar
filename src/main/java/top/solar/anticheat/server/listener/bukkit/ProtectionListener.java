package top.solar.anticheat.server.listener.bukkit;

import java.util.function.Consumer;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import top.solar.anticheat.SolarMain;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.player.PlayerDataManager;
import top.solar.anticheat.server.config.Settings;

public final class ProtectionListener implements Listener {
    private static final List<BlockFace> FACES = List.of(BlockFace.UP, BlockFace.DOWN, BlockFace.NORTH,
            BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST);

    private final Map<UUID, Long> lastClicks = new HashMap<>();
    private final Map<UUID, Integer> fastClicks = new HashMap<>();

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPlace(final BlockPlaceEvent event) {
        if (!this.settings().isPreventAirPlace() || this.settings().isBypassing(event.getPlayer())) return;

        final Block against = event.getBlockAgainst();

        if (against.isEmpty() || against.isLiquid()) this.cancel(event.getPlayer(), "air place", event::setCancelled);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBreak(final BlockBreakEvent event) {
        if (!this.settings().isPreventBreakingSurrounded() || this.settings().isBypassing(event.getPlayer())
                || event.getPlayer().getGameMode() == GameMode.CREATIVE) return;

        if (FACES.stream().allMatch(face -> event.getBlock().getRelative(face).getType().isOccluding())) {
            this.cancel(event.getPlayer(), "surrounded break", event::setCancelled);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onMove(final PlayerMoveEvent event) {
        final Player player = event.getPlayer();

        if (!this.settings().isPreventPhase() || this.settings().isBypassing(player)
                || player.getGameMode().name().equals("SPECTATOR") || player.isInsideVehicle()) return;

        if (this.isInside(event.getTo()) && !this.isInside(event.getFrom())) {
            event.setTo(event.getFrom());
            this.notifyMitigation(player, "Phase");
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onConsume(final PlayerItemConsumeEvent event) {
        final PlayerData data = this.data(event.getPlayer());

        if (data == null || this.settings().isBypassing(event.getPlayer())) return;

        if (data.getMitigationTracker().isSlowdownIgnored()) {
            this.cancel(event.getPlayer(), "no slowdown", event::setCancelled);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    @SuppressWarnings("deprecation")
    public void onDamage(final EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player) || this.settings().isBypassing(player)) return;

        final PlayerData data = this.data(player);

        if (data == null || !data.getMitigationTracker().isSlowdownIgnored()
                || !event.isApplicable(EntityDamageEvent.DamageModifier.BLOCKING)) return;

        event.setDamage(EntityDamageEvent.DamageModifier.BLOCKING, 0.0D);
        this.notifyMitigation(player, "Movement Validation");
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onClick(final InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player) || this.settings().isAllowChestStealers()
                || this.settings().isBypassing(player) || !event.isShiftClick()
                || !event.getView().getTopInventory().getType().name().equals("CHEST")) return;

        final long now = System.currentTimeMillis();
        final Long last = this.lastClicks.put(player.getUniqueId(), now);
        final int fast = last != null && now - last < 60L
                ? this.fastClicks.merge(player.getUniqueId(), 1, Integer::sum)
                : 0;

        if (fast == 0) this.fastClicks.remove(player.getUniqueId());

        if (fast > 4) this.cancel(player, "chest stealer", event::setCancelled);
    }

    @EventHandler
    public void onQuit(final PlayerQuitEvent event) {
        this.lastClicks.remove(event.getPlayer().getUniqueId());
        this.fastClicks.remove(event.getPlayer().getUniqueId());
    }

    private boolean isInside(final Location location) {
        return location.clone().add(0.0D, 0.1D, 0.0D).getBlock().getType().isOccluding()
                && location.clone().add(0.0D, 1.5D, 0.0D).getBlock().getType().isOccluding();
    }

    private void cancel(final Player player, final String type, final Consumer<Boolean> cancel) {
        cancel.accept(true);
        this.notifyMitigation(player, type);
    }

    private void notifyMitigation(final Player player, final String type) {
        final PlayerData data = this.data(player);

        if (data != null) data.getMitigationTracker().notifyMitigation(type);
    }

    private PlayerData data(final Player player) {
        return SolarMain.get(PlayerDataManager.class).get(player.getUniqueId());
    }

    private Settings settings() {
        return SolarMain.get(Settings.class);
    }
}
