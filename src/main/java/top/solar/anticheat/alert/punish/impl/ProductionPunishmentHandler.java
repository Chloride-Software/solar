package top.solar.anticheat.alert.punish.impl;

import top.solar.anticheat.SolarMain;
import top.solar.anticheat.alert.punish.PunishmentHandler;
import top.solar.anticheat.check.Check;
import org.bukkit.Bukkit;

public class ProductionPunishmentHandler implements PunishmentHandler {
    @Override
    public void punish(final Check check) {
        if (!check.isPunishing()) return;

        check.getPunishments().forEach(s -> {
            this.execute(s.replace("%player%", check.getData().getPlayer().getName()));
        });
    }

    private void execute(final String command) {
        Bukkit.getScheduler().runTask(SolarMain.get().getPlugin(),
                () -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command));
    }
}
