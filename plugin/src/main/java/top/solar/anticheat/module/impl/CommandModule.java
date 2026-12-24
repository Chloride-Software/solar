package top.solar.anticheat.module.impl;

import co.aikar.commands.PaperCommandManager;
import lombok.RequiredArgsConstructor;
import org.bukkit.plugin.java.JavaPlugin;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.command.impl.AlertsCommand;
import top.solar.anticheat.command.impl.ChecksCommand;
import top.solar.anticheat.command.impl.HelpCommand;
import top.solar.anticheat.command.impl.InfoCommand;
import top.solar.anticheat.command.impl.MitigationCommand;
import top.solar.anticheat.command.impl.ProfilerCommand;
import top.solar.anticheat.command.impl.ReloadCommand;
import top.solar.anticheat.command.impl.VersionCommand;
import top.solar.anticheat.module.Module;

import java.util.List;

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
                        new MitigationCommand(), new ProfilerCommand(), new ReloadCommand())
                .forEach(manager::registerCommand);
    }
}
