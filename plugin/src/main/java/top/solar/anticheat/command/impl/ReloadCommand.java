package top.solar.anticheat.command.impl;

import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Description;
import co.aikar.commands.annotation.Subcommand;
import org.bukkit.command.CommandSender;
import top.solar.anticheat.command.SolarCommand;
import top.solar.anticheat.module.impl.ConfigModule;
import top.solar.anticheat.server.message.Messages;

@CommandAlias("%command")
public class ReloadCommand extends SolarCommand {
    @Subcommand("reload")
    @Description("Reloads the configuration")
    @CommandPermission("solar.reload")
    public void onReload(final CommandSender sender) {
        ConfigModule.reload();
        this.send(sender, Messages.RELOADED);
    }
}
