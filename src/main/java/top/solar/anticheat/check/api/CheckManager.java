package top.solar.anticheat.check.api;

import lombok.Getter;
import lombok.SneakyThrows;
import top.solar.anticheat.check.Check;
import top.solar.anticheat.check.api.annotations.CheckManifest;
import top.solar.anticheat.check.impl.aim.AimA;
import top.solar.anticheat.check.impl.aim.AimB;
import top.solar.anticheat.check.impl.aura.AuraA;
import top.solar.anticheat.check.impl.aura.AuraC;
import top.solar.anticheat.check.impl.autoclicker.AutoClickerA;
import top.solar.anticheat.check.impl.flight.FlightA;
import top.solar.anticheat.check.impl.flight.FlightB;
import top.solar.anticheat.check.impl.flight.FlightC;
import top.solar.anticheat.check.impl.flight.FlightD;
import top.solar.anticheat.check.impl.groundspoof.GroundSpoofA;
import top.solar.anticheat.check.impl.hitbox.HitboxA;
import top.solar.anticheat.check.impl.interact.InteractA;
import top.solar.anticheat.check.impl.interact.InteractB;
import top.solar.anticheat.check.impl.interact.InteractC;
import top.solar.anticheat.check.impl.protocol.*;
import top.solar.anticheat.check.impl.protocol.*;
import top.solar.anticheat.check.impl.scaffold.ScaffoldA;
import top.solar.anticheat.check.impl.speed.SpeedA;
import top.solar.anticheat.check.impl.speed.SpeedB;
import top.solar.anticheat.check.impl.timer.TimerA;
import top.solar.anticheat.check.impl.velocity.VelocityA;
import top.solar.anticheat.check.impl.velocity.VelocityB;
import top.solar.anticheat.check.impl.velocity.VelocityC;
import top.solar.anticheat.data.PlayerData;

import java.util.ArrayList;
import java.util.List;

@Getter
public final class CheckManager {
    private final List<Class<?>> checks = new ArrayList<>();

    public CheckManager() {
        this.checks.add(AimA.class);
        this.checks.add(AimB.class);

        this.checks.add(AuraA.class);
        this.checks.add(AuraC.class);

        this.checks.add(AutoClickerA.class);

        this.checks.add(FlightA.class);
        this.checks.add(FlightB.class);
        this.checks.add(FlightC.class);
        this.checks.add(FlightD.class);

        this.checks.add(GroundSpoofA.class);

        this.checks.add(HitboxA.class);

        this.checks.add(InteractA.class);
        this.checks.add(InteractB.class);
        this.checks.add(InteractC.class);

        this.checks.add(ProtocolA.class);
        this.checks.add(ProtocolB.class);
        this.checks.add(ProtocolC.class);
        this.checks.add(ProtocolD.class);
        this.checks.add(ProtocolE.class);
        this.checks.add(ProtocolF.class);
        this.checks.add(ProtocolG.class);
        this.checks.add(ProtocolH.class);

        this.checks.add(ScaffoldA.class);

        this.checks.add(SpeedA.class);
        this.checks.add(SpeedB.class);

        this.checks.add(TimerA.class);

        this.checks.add(VelocityA.class);
        this.checks.add(VelocityB.class);
        this.checks.add(VelocityC.class);
    }

    @SneakyThrows
    public List<Check> loadChecks(final PlayerData data) {
        final List<Check> checkList = new ArrayList<>();

        for (final Class<?> check : this.checks) {
            final CheckManifest manifest = check.getAnnotation(CheckManifest.class);

            if (manifest != null && !data.getVersion().supports(manifest.support())) {
                continue;
            }

            checkList.add((Check) check.getConstructor(PlayerData.class).newInstance(data));
        }

        return checkList;
    }
}