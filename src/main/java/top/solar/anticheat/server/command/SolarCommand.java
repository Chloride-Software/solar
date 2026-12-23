package top.solar.anticheat.server.command;

import co.aikar.commands.BaseCommand;
import org.bukkit.command.CommandSender;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.util.string.ChatUtil;

public abstract class SolarCommand extends BaseCommand {
    protected final void send(final CommandSender sender, final String... messages) {
        for (final String message : messages) {
            sender.sendMessage(ChatUtil.translate(message.replace("/solar ",
                    "/" + SolarMain.get().getPlugin().getConfig().getString("command", "solar") + " ")));
        }
    }
}
