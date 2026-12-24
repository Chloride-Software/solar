package top.solar.anticheat.listener;

import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.user.PlayerDataManager;

public final class CheckListener implements Listener {
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPlace(final BlockPlaceEvent event) {
        this.dispatch(event.getPlayer(), event);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBreak(final BlockBreakEvent event) {
        this.dispatch(event.getPlayer(), event);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onMove(final PlayerMoveEvent event) {
        this.dispatch(event.getPlayer(), event);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onConsume(final PlayerItemConsumeEvent event) {
        this.dispatch(event.getPlayer(), event);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onDamage(final EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player player) this.dispatch(player, event);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onClick(final InventoryClickEvent event) {
        this.dispatch(event.getWhoClicked(), event);
    }

    private void dispatch(final HumanEntity player, final Event event) {
        final PlayerData data = SolarMain.get(PlayerDataManager.class).get(player.getUniqueId());

        if (data != null) data.handle(event);
    }
}
