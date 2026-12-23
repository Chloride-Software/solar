package top.solar.anticheat.server.command.impl;

import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Description;
import co.aikar.commands.annotation.Subcommand;
import org.bukkit.command.CommandSender;
import top.solar.anticheat.server.command.SolarCommand;
import top.solar.anticheat.server.message.Messages;

@CommandAlias("%command")
public class HelpCommand extends SolarCommand {
    @Default
    @CommandPermission("solar.command")
    public void onRoot(final CommandSender sender, final String[] args) {
        if (args.length == 0) {
            this.onHelp(sender);
        } else {
            this.send(sender, Messages.UNKNOWN_SUBCOMMAND);
        }
    }

    @Subcommand("help")
    @Description("Shows the command help")
    @CommandPermission("solar.command")
    public void onHelp(final CommandSender sender) {
        this.send(sender, Messages.HELP);
    }
}
