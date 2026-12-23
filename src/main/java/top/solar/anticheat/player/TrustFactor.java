package top.solar.anticheat.player;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TrustFactor {
    GREEN("&aGreen"),
    YELLOW("&eYellow"),
    ORANGE("&6Orange"),
    RED("&cRed"),
    DARK_RED("&4Dark Red");

    private final String displayName;
}
