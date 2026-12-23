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
    public final String ALERT = "&6Solar &6> &6{player} &7failed &e{check} &6({type}){dev} &8| &6x{vl}";
    public final String[] HELP = {
            PREFIX + "&eSolar Anticheat &f- Command help",
            PREFIX + "&e/solar alerts &f- Toggles the alerts",
            PREFIX + "&e/solar info <player> [-v] &f- Get user's info",
            PREFIX + "&e/solar checks <player> &f- View a player's checks",
            PREFIX + "&e/solar version &f- View version info"
    };
    public final String[] VERSION = {
            PREFIX + "&fThis server is running &eSolar AntiCheat&f,",
            PREFIX + "&fan advanced cheat prevention solution.",
            PREFIX + "&fVersion: &e{version}"
    };
}
