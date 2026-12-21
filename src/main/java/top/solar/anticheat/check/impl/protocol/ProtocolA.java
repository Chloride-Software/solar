package top.solar.anticheat.check.impl.protocol;

import top.solar.anticheat.check.Check;
import top.solar.anticheat.check.api.annotations.CheckManifest;
import top.solar.anticheat.check.type.RotationCheck;
import top.solar.anticheat.data.PlayerData;
import top.solar.anticheat.exempt.ExemptType;
import top.solar.anticheat.version.ProtocolSupport;
import top.solar.anticheat.update.RotationUpdate;

@CheckManifest(name = "Protocol", type = "A", description = "Detects pitch over 90.", support = ProtocolSupport.ALL)
public final class ProtocolA extends Check implements RotationCheck {
    public ProtocolA(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final RotationUpdate update) {
        if (this.isExempt(ExemptType.TELEPORT)) return;

        final float pitch = Math.abs(update.getPitch());

        if (pitch > 90.0F) {
            this.fail("p: " + pitch);
        }
    }
}
