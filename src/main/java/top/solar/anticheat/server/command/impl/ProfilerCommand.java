package top.solar.anticheat.server.command.impl;

import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Description;
import co.aikar.commands.annotation.Subcommand;
import org.bukkit.command.CommandSender;
import top.solar.anticheat.server.command.SolarCommand;
import top.solar.anticheat.server.message.Messages;
import top.solar.anticheat.util.Profiler;

@CommandAlias("%command")
public class ProfilerCommand extends SolarCommand {
    @Subcommand("profiler")
    @Description("View component timings")
    @CommandPermission("solar.profiler")
    public void onProfiler(final CommandSender sender) {
        Profiler.report().forEach(line -> this.send(sender, line));
    }
}
