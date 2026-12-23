package top.solar.anticheat.server.command.impl;

import top.solar.anticheat.server.message.Messages;
import co.aikar.commands.annotation.*;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.server.command.SolarCommand;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.player.PlayerDataManager;
import top.solar.anticheat.util.string.ChatUtil;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;

@CommandAlias("%command")
public class ChecksCommand extends SolarCommand {
    @Subcommand("checks")
    @Description("View enabled checks for player")
    @CommandPermission("solar.checks")
    public void onCommand(final CommandSender sender, @Name("target") final OnlinePlayer onlinePlayer) {
        final Player player = onlinePlayer.getPlayer();
        final PlayerData data = SolarMain.get(PlayerDataManager.class).get(player.getUniqueId());

        this.send(sender, Messages.LINE);
        this.send(sender, "&fChecks for &f" + player.getName() + "&e:");

        for (final Part check : data.getParts()) {
            final String message = ChatUtil.translate(" &f- &e" + check.getName() + "&6(&e" + check.getType() + "&6) &8- &e" + check.getState().getDisplayName());

            final List<String> hover = Arrays.asList(
                    "&6" + check.getDescription(),
                    " ",
                    "&eMaxVl: &f" + check.getCheck().getMaxVl(),
                    "&eState: &f" + check.getState().getDisplayName(),
                    " ",
                    "&eCommands:",
                    (check.getCheck().getPunishments().isEmpty() ? "&fEmpty" : String.join("\n", check.getCheck().getPunishments()))
            );

            final TextComponent checksFormat = new TextComponent(message);
            final BaseComponent[] baseComponents = new ComponentBuilder(ChatUtil.translate(String.join("\n", hover))).create();

            checksFormat.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, baseComponents));

            if (sender instanceof Player player1) {

                player1.spigot().sendMessage(checksFormat);
            } else {
                sender.sendMessage(ChatUtil.translate(message));
            }
        }

        this.send(sender, Messages.LINE);
    }
}
