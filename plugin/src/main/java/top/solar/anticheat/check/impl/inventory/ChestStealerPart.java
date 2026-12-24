package top.solar.anticheat.check.impl.inventory;

import org.bukkit.event.Event;
import org.bukkit.event.inventory.InventoryClickEvent;
import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.PartInfo;
import top.solar.anticheat.check.type.BukkitCheck;
import top.solar.anticheat.network.version.ProtocolSupport;
import top.solar.anticheat.user.PlayerData;

@PartInfo(category = Category.INVENTORY, name = "ChestStealer", description = "Prevents taking items out of chests too fast.", support = ProtocolSupport.ALL)
public final class ChestStealerPart extends Part implements BukkitCheck {
    private static final long FAST_MILLIS = 60L;

    private long lastClick;
    private int fastClicks;

    public ChestStealerPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final Event event) {
        if (!(event instanceof InventoryClickEvent click) || !click.isShiftClick()
                || !click.getView().getTopInventory().getType().name().equals("CHEST")) return;

        final long now = System.currentTimeMillis();
        final long delay = now - this.lastClick;

        this.fastClicks = delay < FAST_MILLIS ? this.fastClicks + 1 : 0;
        this.lastClick = now;

        if (this.fastClicks > 4 && this.prevent("delay: " + delay)) click.setCancelled(true);
    }
}
