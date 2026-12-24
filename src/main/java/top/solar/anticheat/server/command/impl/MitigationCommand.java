package top.solar.anticheat.server.command.impl;

import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Description;
import co.aikar.commands.annotation.Subcommand;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import top.solar.anticheat.server.command.SolarCommand;
import top.solar.anticheat.server.message.Messages;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.server.alert.ViewerSettings;

@CommandAlias("%command")
public class MitigationCommand extends SolarCommand {
    @Subcommand("mitigation")
    @Description("Toggles your mitigation alerts")
    @CommandPermission("solar.mitigation")
    public void onMitigation(final CommandSender sender) {
        if (!(sender instanceof Player player)) {
            this.send(sender, Messages.PLAYERS_ONLY);
            return;
        }

        final boolean enabled = SolarMain.get(ViewerSettings.class).toggleMitigations(player.getUniqueId());

        this.send(sender, enabled ? Messages.MITIGATIONS_ON : Messages.MITIGATIONS_OFF);
    }
}
