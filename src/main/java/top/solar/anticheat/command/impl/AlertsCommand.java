package top.solar.anticheat.command.impl;

import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Description;
import co.aikar.commands.annotation.Subcommand;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.alert.AlertManager;
import top.solar.anticheat.command.AntiHaxermanCommand;
import top.solar.anticheat.data.PlayerData;
import top.solar.anticheat.data.PlayerDataManager;
import top.solar.anticheat.util.string.ChatUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("ahm")
public class AlertsCommand extends AntiHaxermanCommand {
    @Subcommand("alerts")
    @Description("Toggles your anti-cheat alerts")
    @CommandPermission("ahm.alerts")
    public void onCommand(final CommandSender sender) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be executed by players.");
            return;
        }

        final Player player = ((Player) sender).getPlayer();
        final PlayerData data = SolarMain.get(PlayerDataManager.class).get(player.getUniqueId());

        if (SolarMain.get(AlertManager.class).toggleAlerts(data)) {
            player.sendMessage(ChatUtil.translate("&aYou are now viewing alerts!"));
        } else {
            player.sendMessage(ChatUtil.translate("&cYou are no longer viewing alerts!"));
        }
    }
}
