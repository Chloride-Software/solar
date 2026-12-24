package top.solar.anticheat.command.impl;

import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Description;
import co.aikar.commands.annotation.Subcommand;
import org.bukkit.command.CommandSender;
import top.solar.anticheat.command.SolarCommand;
import top.solar.anticheat.server.profiler.Profiler;

@CommandAlias("%command")
public class ProfilerCommand extends SolarCommand {
    @Subcommand("profiler")
    @Description("View component timings")
    @CommandPermission("solar.profiler")
    public void onProfiler(final CommandSender sender) {
        Profiler.report().forEach(line -> this.send(sender, line));
    }
}
