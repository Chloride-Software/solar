package top.solar.anticheat.command.impl;

import co.aikar.commands.annotation.*;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.command.AntiHaxermanCommand;
import top.solar.anticheat.data.PlayerData;
import top.solar.anticheat.data.PlayerDataManager;
import top.solar.anticheat.util.player.TrackerEntity;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.List;

@CommandAlias("ahm")
public class InfoCommand extends AntiHaxermanCommand {
    @Subcommand("info")
    @Description("View information about a player")
    @CommandPermission("ahm.info")
    public void onCommand(final CommandSender sender, @Name("target") final OnlinePlayer onlinePlayer) {
        final Player player = onlinePlayer.getPlayer();
        final PlayerData data = SolarMain.get(PlayerDataManager.class).get(player.getUniqueId());

        final String lastTransaction = new SimpleDateFormat("hh:mm:ss:ms aaa")
                .format(data.getConnectionTracker().getLastTransaction());
        final TrackerEntity target = data.getActionTracker().getTarget();
        final Player targetPlayer = target == null || target.getUuid() == null ? null : Bukkit.getPlayer(target.getUuid());
        final String lastEntity = target == null ? "None"
                : targetPlayer == null ? "#" + target.getEntityId() : targetPlayer.getName();

        final List<String> message = Arrays.asList(
                "&cInformation for &f" + player.getName() + "&c:",
                " &f- &cClient Version: &7" + data.getVersion().getClient().getReleaseName(),
                " &f- &cEnabled Checks: &7" + data.getChecks().size(),
                " &f- &cTracked Entities: &7" + data.getEntityTracker().getTrackerMap().size(),
                " &f- &cLast Transaction Received: &7" + lastTransaction,
                " &f- &cLast Target: &7" + lastEntity,
                " &f- &cSensitivity: &7" + data.getRotationTracker().getSensitivity() + "%",
                " &f- &cTransaction Ping: &7" + data.getConnectionTracker().getTransactionPing() + "ms",
                " &f- &cKeep Alive Ping: &7" + data.getConnectionTracker().getKeepAlivePing() + "ms"
        );

        sendLineBreak(sender);
        sendMessage(sender, String.join("\n", message));
        sendLineBreak(sender);
    }
}
