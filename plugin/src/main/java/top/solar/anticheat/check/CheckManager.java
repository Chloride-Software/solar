package top.solar.anticheat.check;

import lombok.Getter;
import lombok.SneakyThrows;
import top.solar.anticheat.SolarMain;
import top.solar.anticheat.check.impl.blockinteract.AirPlacePart;
import top.solar.anticheat.check.impl.blockinteract.PlacementPart;
import top.solar.anticheat.check.impl.combat.ConstantPart;
import top.solar.anticheat.check.impl.combat.RoundingPart;
import top.solar.anticheat.check.impl.cpslimit.LeftPart;
import top.solar.anticheat.check.impl.cpslimit.RightPart;
import top.solar.anticheat.check.impl.groundspoof.ClaimPart;
import top.solar.anticheat.check.impl.inventory.ChestStealerPart;
import top.solar.anticheat.check.impl.killaura.MultiTargetPart;
import top.solar.anticheat.check.impl.killaura.NoSwingPart;
import top.solar.anticheat.check.impl.killaura.SwingStreakPart;
import top.solar.anticheat.check.impl.killaura.WhilePlacingPart;
import top.solar.anticheat.check.impl.latency.BacktrackPart;
import top.solar.anticheat.check.impl.movement.FallPart;
import top.solar.anticheat.check.impl.movement.FrictionPart;
import top.solar.anticheat.check.impl.movement.GravityPart;
import top.solar.anticheat.check.impl.movement.JumpPart;
import top.solar.anticheat.check.impl.movement.NoSlowdownPart;
import top.solar.anticheat.check.impl.movement.SpeedPart;
import top.solar.anticheat.check.impl.movement.StepPart;
import top.solar.anticheat.check.impl.occludedinteract.SurroundedPart;
import top.solar.anticheat.check.impl.phase.EnterPart;
import top.solar.anticheat.check.impl.protocol.DuplicateKeepAlivePart;
import top.solar.anticheat.check.impl.protocol.PitchPart;
import top.solar.anticheat.check.impl.protocol.PostAttackPart;
import top.solar.anticheat.check.impl.protocol.PostDigPart;
import top.solar.anticheat.check.impl.protocol.PostPlacePart;
import top.solar.anticheat.check.impl.protocol.PostSwingPart;
import top.solar.anticheat.check.impl.protocol.SelfInteractPart;
import top.solar.anticheat.check.impl.reach.HitboxPart;
import top.solar.anticheat.check.impl.scaffold.DownwardsPart;
import top.solar.anticheat.check.impl.tickspeed.BalancePart;
import top.solar.anticheat.check.impl.velocity.HorizontalPart;
import top.solar.anticheat.check.impl.velocity.VerticalDecayPart;
import top.solar.anticheat.check.impl.velocity.VerticalPart;
import top.solar.anticheat.server.config.ConfigManager;
import top.solar.anticheat.server.config.Settings;
import top.solar.anticheat.user.PlayerData;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Getter
public final class CheckManager {
    private final List<Class<? extends Part>> parts = List.of(
            GravityPart.class,
            JumpPart.class,
            StepPart.class,
            FallPart.class,
            SpeedPart.class,
            FrictionPart.class,
            NoSlowdownPart.class,
            HorizontalPart.class,
            VerticalPart.class,
            VerticalDecayPart.class,
            ClaimPart.class,
            BalancePart.class,
            HitboxPart.class,
            BacktrackPart.class,
            MultiTargetPart.class,
            NoSwingPart.class,
            SwingStreakPart.class,
            WhilePlacingPart.class,
            RoundingPart.class,
            ConstantPart.class,
            DownwardsPart.class,
            PlacementPart.class,
            AirPlacePart.class,
            SurroundedPart.class,
            EnterPart.class,
            ChestStealerPart.class,
            LeftPart.class,
            RightPart.class,
            PitchPart.class,
            SelfInteractPart.class,
            PostAttackPart.class,
            PostSwingPart.class,
            PostDigPart.class,
            PostPlacePart.class,
            DuplicateKeepAlivePart.class
    );

    private boolean isAllowed(final PartInfo info) {
        final Settings settings = SolarMain.get(Settings.class);

        return (settings.isTimeBasedDetections() || !info.timeBased())
                && (settings.isExperimentalDetections() || info.state() == CheckState.STABLE)
                && (!settings.isAllowAutoClickers() || info.category() != Category.AUTO_CLICKER)
                && (!settings.isAllowChestStealers() || info.category() != Category.INVENTORY);
    }

    @SneakyThrows
    public List<Part> loadParts(final PlayerData data) {
        final Map<String, Boolean> enabled = SolarMain.get(ConfigManager.class).getEnabledMap();
        final Map<Category, Check> checks = data.getChecks();
        final List<Part> loaded = new ArrayList<>();

        checks.values().forEach(Check::configure);

        for (final Class<? extends Part> type : this.parts) {
            final PartInfo info = type.getAnnotation(PartInfo.class);
            final String name = info.category().getDisplayName();

            if (!this.isAllowed(info)
                    || !data.getVersion().supports(info.support())
                    || !enabled.get(name)
                    || !enabled.get(name + "." + info.name())) continue;

            final Part part = type.getConstructor(PlayerData.class).newInstance(data);
            part.setCheck(checks.computeIfAbsent(info.category(), category -> new Check(data, category)));
            loaded.add(part);
        }

        return loaded;
    }
}
