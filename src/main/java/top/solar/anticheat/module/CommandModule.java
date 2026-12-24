package top.solar.anticheat.module;

import top.solar.anticheat.server.command.impl.ProfilerCommand;
import top.solar.anticheat.server.command.impl.MitigationCommand;
import co.aikar.commands.PaperCommandManager;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.bukkit.plugin.java.JavaPlugin;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.server.command.impl.AlertsCommand;
import top.solar.anticheat.server.command.impl.ChecksCommand;
import top.solar.anticheat.server.command.impl.HelpCommand;
import top.solar.anticheat.server.command.impl.InfoCommand;
import top.solar.anticheat.server.command.impl.VersionCommand;

@RequiredArgsConstructor
public final class CommandModule implements Module {
    private final JavaPlugin plugin;

    @Override
    public void enable() {
        final PaperCommandManager manager = new PaperCommandManager(this.plugin);
        SolarMain.install(PaperCommandManager.class, manager);

        manager.getCommandReplacements()
                .addReplacement("command", this.plugin.getConfig().getString("command", "solar"));

        List.of(new HelpCommand(), new VersionCommand(), new AlertsCommand(), new InfoCommand(), new ChecksCommand(),
                        new MitigationCommand(), new ProfilerCommand())
                .forEach(manager::registerCommand);
    }
}
