package top.solar.anticheat.command.impl;

import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Description;
import co.aikar.commands.annotation.Subcommand;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.command.SolarCommand;
import top.solar.anticheat.server.message.Messages;
import top.solar.anticheat.user.settings.ViewerSettings;

@CommandAlias("%command")
public class AlertsCommand extends SolarCommand {
    @Subcommand("alerts")
    @Description("Toggles your anti-cheat alerts")
    @CommandPermission("solar.alerts")
    public void onAlerts(final CommandSender sender) {
        if (!(sender instanceof Player)) {
            this.send(sender, Messages.PLAYERS_ONLY);
            return;
        }

        final boolean enabled = SolarMain.get(ViewerSettings.class).toggleAlerts(((Player) sender).getUniqueId());

        this.send(sender, enabled ? Messages.ALERTS_ON : Messages.ALERTS_OFF);
    }
}
