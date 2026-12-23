package top.solar.anticheat.check.impl.protocol;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.Part;
import top.solar.anticheat.check.api.annotations.PartInfo;
import top.solar.anticheat.check.type.RotationCheck;
import top.solar.anticheat.player.PlayerData;
import top.solar.anticheat.player.exempt.ExemptType;
import top.solar.anticheat.network.version.ProtocolSupport;
import top.solar.anticheat.movement.update.RotationUpdate;

@PartInfo(category = Category.INVALID_PROTOCOL, name = "Pitch", description = "Detects pitch over 90.", support = ProtocolSupport.ALL)
public final class PitchPart extends Part implements RotationCheck {
    public PitchPart(final PlayerData data) {
        super(data);
    }

    @Override
    public void handle(final RotationUpdate update) {
        if (this.isExempt(ExemptType.TELEPORT)) return;

        final float pitch = Math.abs(update.pitch());

        if (pitch > 90.0F) {
            this.fail("p: " + pitch);
        }
    }
}
