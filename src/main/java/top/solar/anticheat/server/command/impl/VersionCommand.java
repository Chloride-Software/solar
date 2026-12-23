package top.solar.anticheat.server.command.impl;

import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Description;
import co.aikar.commands.annotation.Subcommand;
import org.bukkit.command.CommandSender;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.server.command.SolarCommand;
import top.solar.anticheat.server.message.Messages;

@CommandAlias("%command")
public class VersionCommand extends SolarCommand {
    @Subcommand("version")
    @Description("View version info")
    @CommandPermission("solar.version")
    public void onVersion(final CommandSender sender) {
        final String version = SolarMain.get().getPlugin().getDescription().getVersion();

        for (final String line : Messages.VERSION) {
            this.send(sender, line.replace("{version}", version));
        }
    }
}
