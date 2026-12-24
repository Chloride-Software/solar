package top.solar.anticheat.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.alert.AlertManager;
import top.solar.anticheat.server.config.Settings;
import top.solar.anticheat.user.PlayerData;
import top.solar.anticheat.user.PlayerDataManager;
import top.solar.anticheat.user.settings.ViewerSettings;

public final class RegistrationListener implements Listener {
    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(final PlayerJoinEvent event) {
        SolarMain.get(ViewerSettings.class).initialize(event.getPlayer().getUniqueId(),
                SolarMain.get().getPlugin().getConfig().getBoolean("enable_alerts_automatically")
                        && event.getPlayer().hasPermission("solar.alerts"));
        SolarMain.get(ViewerSettings.class).initializeMitigations(event.getPlayer().getUniqueId(),
                SolarMain.get(Settings.class).isEnableMitigationsAutomatically()
                        && event.getPlayer().hasPermission("solar.mitigation"));
        SolarMain.get(PlayerDataManager.class).add(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerLeave(final PlayerQuitEvent event) {
        final PlayerDataManager dataManager = SolarMain.get(PlayerDataManager.class);
        final PlayerData data = dataManager.get(event.getPlayer().getUniqueId());

        if (data == null) return;

        dataManager.remove(event.getPlayer());
        SolarMain.get(AlertManager.class).forget(event.getPlayer().getUniqueId());
    }
}
