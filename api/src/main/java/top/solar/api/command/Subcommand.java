package top.solar.api.command;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import org.bukkit.command.CommandSender;

/**
 * A subcommand another plugin adds under /solar.
 */
@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public abstract class Subcommand {
    private final String label;
    /**
     * Hidden subcommands work, but are left out of /solar help.
     */
    private final boolean hidden;
    /**
     * Null if solar.command is enough.
     */
    private final String permission;

    public Subcommand(final String label) {
        this(label, false, null);
    }

    /**
     * @param args the arguments after the label
     */
    public abstract void execute(CommandSender sender, String label, String[] args);
}
