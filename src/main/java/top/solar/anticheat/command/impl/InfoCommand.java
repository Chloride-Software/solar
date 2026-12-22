package top.solar.anticheat.command.impl;

import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Description;
import co.aikar.commands.annotation.Name;
import co.aikar.commands.annotation.Optional;
import co.aikar.commands.annotation.Subcommand;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.command.SolarCommand;
import top.solar.anticheat.data.PlayerData;
import top.solar.anticheat.data.PlayerDataManager;
import top.solar.anticheat.message.Messages;
import top.solar.anticheat.net.BrandListener;
import top.solar.anticheat.util.player.TrackerEntity;

@CommandAlias("solar")
public class InfoCommand extends SolarCommand {
    @Subcommand("info")
    @Description("View information about a player")
    @CommandPermission("solar.info")
    @CommandCompletion("@players -v")
    public void onInfo(final CommandSender sender, @Name("target") final String name,
                       @Optional final String flag) {
        final Player player = Bukkit.getPlayerExact(name);
        final PlayerData data = player == null ? null : SolarMain.get(PlayerDataManager.class).get(player.getUniqueId());

        if (data == null) {
            this.send(sender, Messages.PLAYER_OFFLINE);
            return;
        }

        final Location location = player.getLocation();

        this.send(sender,
                Messages.PREFIX + "&fInformation for &e" + player.getName() + "&f:",
                "&6Username: &e" + player.getName(),
                "&6Version: &e" + data.getVersion().client().getReleaseName(),
                "&6Client: &e" + SolarMain.get(BrandListener.class).getBrand(player.getUniqueId()),
                "&6Ping: &e" + data.getConnectionTracker().getTransactionPing() + "ms",
                "&6Combat mitigation: &efalse",
                "&6Game mode: &e" + player.getGameMode().name(),
                "&6Flying: &e" + player.isFlying(),
                "&6Position: &e" + location.getBlockX() + " " + location.getBlockY() + " " + location.getBlockZ(),
                "&6Ticks existed: &e" + data.getTicks(),
                "&6Trust Factor: " + data.getTrustFactor().getDisplayName());

        if ("-v".equalsIgnoreCase(flag)) this.sendDebug(sender, data);
    }

    private void sendDebug(final CommandSender sender, final PlayerData data) {
        final TrackerEntity target = data.getActionTracker().getTarget();
        final Player targetPlayer = target == null || target.getUuid() == null ? null : Bukkit.getPlayer(target.getUuid());
        final String lastTarget = target == null ? "None"
                : targetPlayer == null ? "#" + target.getEntityId() : targetPlayer.getName();
        final String lastTransaction = new SimpleDateFormat("HH:mm:ss.SSS")
                .format(new Date(data.getConnectionTracker().getLastTransaction()));

        this.send(sender,
                "&6Enabled checks: &e" + data.getChecks().stream().filter(check -> check.isEnabled()).count(),
                "&6Tracked entities: &e" + data.getEntityTracker().getTrackerMap().size(),
                "&6Last transaction: &e" + lastTransaction,
                "&6Last target: &e" + lastTarget,
                "&6Sensitivity: &e" + data.getRotationTracker().getSensitivity() + "%",
                "&6Keep alive ping: &e" + data.getConnectionTracker().getKeepAlivePing() + "ms");
    }
}
