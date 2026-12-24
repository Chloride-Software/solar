package top.solar.anticheat.user.exempt;

import lombok.Getter;
import org.bukkit.util.NumberConversions;
import top.solar.anticheat.user.PlayerData;

import java.util.function.Function;

@Getter
public enum ExemptType {
    CHUNK(data -> !data.getPlayer().getWorld().isChunkLoaded(
            NumberConversions.floor(data.getPositionTracker().getX()) >> 4,
            NumberConversions.floor(data.getPositionTracker().getZ()) >> 4
    )),

    JOIN(data -> data.getTicks() < 150),

    VEHICLE(data -> data.getPlayer().isInsideVehicle()),

    TELEPORT(data -> data.getPositionTracker().isTeleported()),

    TELEPORTED_RECENTLY(data -> data.getPositionTracker().getTicksSinceTeleport().hasNotPassed(2)),

    VELOCITY(data -> data.getVelocityTracker().getTicksSinceVelocity() == 1),

    SLOW(data -> !data.getPositionTracker().isLastPosition()
            || !data.getPositionTracker().isLastLastPosition()),

    LIQUID(data -> data.getPositionTracker().isInLiquid()),

    WEB(data -> data.getPositionTracker().isWeb()
            || data.getPositionTracker().isLastWeb()),

    CLIMBABLE(data -> data.getPositionTracker().isClimbable()
            || data.getPositionTracker().isLastClimbable()),

    PISTON(data -> data.getPositionTracker().isPistonMoving()),

    BOAT(data -> data.getPositionTracker().isBoat()),

    SLIME(data -> data.getPositionTracker().isSlime()
            || data.getPositionTracker().isLastSlime()),

    ICE(data -> data.getPositionTracker().isIce()
            || data.getPositionTracker().isLastIce()),

    AIM(data -> data.getActionTracker().getAttackTimer().hasPassed(3)
            || data.getPositionTracker().getTicksSinceTeleport().hasNotPassed(2)),

    EXPLOSION(data -> data.getVelocityTracker().getTicksSinceExplosion() < 2),

    FLIGHT(data -> data.getFlightTracker().canFly()),

    UNSTABLE_BOX(data -> data.getPositionTracker().isUnstableBox()
            || data.getPositionTracker().isLastUnstableBox()),

    CHUNK_LOADING(data -> data.getPositionTracker().getTicksSinceFarTeleport().hasNotPassed(100)
            && Math.abs(data.getPositionTracker().getDeltaY() + 0.1D * 0.9800000190734863D) < 1.0E-6D);

    private final Function<PlayerData, Boolean> exception;

    ExemptType(final Function<PlayerData, Boolean> exception) {
        this.exception = exception;
    }
}
