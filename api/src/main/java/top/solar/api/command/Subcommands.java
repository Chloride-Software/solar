package top.solar.api.command;

import org.bukkit.plugin.Plugin;

import java.util.Map;

public interface Subcommands {
    /**
     * The subcommand stops working once the plugin is disabled.
     *
     * @throws IllegalArgumentException if the label is taken by Solar or another plugin
     */
    void registerSubcommand(Subcommand subcommand, Plugin plugin);

    Map<String, Subcommand> subcommands(Plugin plugin);
}
