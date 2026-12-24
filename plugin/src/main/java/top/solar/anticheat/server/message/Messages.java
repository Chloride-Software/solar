package top.solar.anticheat.server.message;

import lombok.experimental.UtilityClass;

@UtilityClass
public class Messages {
    public final String PREFIX = "&eSolar &6| ";
    public final String LINE = "&6&m-------------------------------------------------";
    public final String UNKNOWN_SUBCOMMAND = PREFIX + "&cUnknown subcommand, use /solar help for help";
    public final String PLAYER_OFFLINE = PREFIX + "&cInvalid usage, this player is not online.";
    public final String PLAYERS_ONLY = PREFIX + "&cThis command can only be executed by players.";
    public final String ALERTS_ON = PREFIX + "&fYou have &aenabled &fanticheat alerts";
    public final String ALERTS_OFF = PREFIX + "&fYou have &cdisabled &fanticheat alerts";
    public final String ALERT = "&6Solar &6> &6{player} &7failed &e{check} &8| &6x{vl}";
    public final String MITIGATION = "&6Solar &6> &6{player} &7was mitigated for &e{type}";
    public final String MITIGATIONS_ON = PREFIX + "&fYou have &aenabled &fmitigation alerts";
    public final String MITIGATIONS_OFF = PREFIX + "&fYou have &cdisabled &fmitigation alerts";
    public final String RELOADED = PREFIX + "&fThe configuration has been &areloaded";
    public final String HELP_ENTRY = PREFIX + "&e/solar {label}";

    public final String[] HELP = {
            PREFIX + "&eSolar Anticheat &f- Command help",
            PREFIX + "&e/solar alerts &f- Toggles the alerts",
            PREFIX + "&e/solar mitigation &f- Toggles mitigation alerts",
            PREFIX + "&e/solar profiler &f- View timings",
            PREFIX + "&e/solar info <player> [-v] &f- Get user's info",
            PREFIX + "&e/solar checks <player> &f- View a player's checks",
            PREFIX + "&e/solar version &f- View version info",
            PREFIX + "&e/solar reload &f- Reloads the configuration"
    };
    public final String[] VERSION = {
            PREFIX + "&fThis server is running &eSolar AntiCheat&f,",
            PREFIX + "&fan advanced cheat prevention solution.",
            PREFIX + "&fVersion: &e{version}"
    };
}
