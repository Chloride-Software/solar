package top.solar.anticheat.command.impl;

import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Description;
import co.aikar.commands.annotation.Subcommand;
import org.bukkit.command.CommandSender;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.command.SolarCommand;
import top.solar.anticheat.command.SubcommandRegistry;
import top.solar.anticheat.server.message.Messages;

import java.util.Arrays;

@CommandAlias("%command")
public class HelpCommand extends SolarCommand {
    @Default
    @CommandPermission("solar.command")
    public void onRoot(final CommandSender sender, final String[] args) {
        if (args.length == 0) {
            this.onHelp(sender);
            return;
        }

        final top.solar.api.command.Subcommand subcommand = SolarMain.get(SubcommandRegistry.class).find(args[0]);

        if (subcommand == null || !this.canUse(sender, subcommand)) {
            this.send(sender, Messages.UNKNOWN_SUBCOMMAND);
            return;
        }

        subcommand.execute(sender, args[0], Arrays.copyOfRange(args, 1, args.length));
    }

    @Subcommand("help")
    @Description("Shows the command help")
    @CommandPermission("solar.command")
    public void onHelp(final CommandSender sender) {
        this.send(sender, Messages.HELP);

        for (final top.solar.api.command.Subcommand subcommand : SolarMain.get(SubcommandRegistry.class).visible()) {
            if (this.canUse(sender, subcommand)) {
                this.send(sender, Messages.HELP_ENTRY.replace("{label}", subcommand.label()));
            }
        }
    }

    private boolean canUse(final CommandSender sender, final top.solar.api.command.Subcommand subcommand) {
        return subcommand.permission() == null || sender.hasPermission(subcommand.permission());
    }
}
