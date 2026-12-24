package top.solar.anticheat.util.player;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public final class TrackerEntity {
    private final int entityId;
    private final UUID uuid;
    public double serverPosX, serverPosY, serverPosZ;
    private volatile boolean confirmed;
    private double sentX, sentY, sentZ;
    private long pendingSince;
    private int pending;
    private double posX, posY, posZ;
    private double lastPosX, lastPosY, lastPosZ;

    private double otherPlayerMPX, otherPlayerMPY, otherPlayerMPZ;
    private int otherPlayerMPPosRotationIncrements;

    public TrackerEntity(final int id, final UUID uuid, final double x, final double y, final double z) {
        this.entityId = id;
        this.uuid = uuid;

        this.serverPosX = x;
        this.serverPosY = y;
        this.serverPosZ = z;

        this.sentX = x;
        this.sentY = y;
        this.sentZ = z;
    }

    public void send(final double x, final double y, final double z) {
        this.sentX = x;
        this.sentY = y;
        this.sentZ = z;

        if (this.pending++ == 0) this.pendingSince = System.currentTimeMillis();
    }

    public void acknowledge() {
        this.pendingSince = --this.pending == 0 ? 0L : System.currentTimeMillis();
    }

    public void update() {
        if (this.otherPlayerMPPosRotationIncrements > 0) {
            final double d0 = this.posX + (this.otherPlayerMPX - this.posX) / this.otherPlayerMPPosRotationIncrements;
            final double d1 = this.posY + (this.otherPlayerMPY - this.posY) / this.otherPlayerMPPosRotationIncrements;
            final double d2 = this.posZ + (this.otherPlayerMPZ - this.posZ) / this.otherPlayerMPPosRotationIncrements;

            this.otherPlayerMPPosRotationIncrements--;
            this.setPosition(d0, d1, d2);
        }
    }

    public void setPosition(final double x, final double y, final double z) {
        this.lastPosX = this.posX;
        this.lastPosY = this.posY;
        this.lastPosZ = this.posZ;

        this.posX = x;
        this.posY = y;
        this.posZ = z;
    }

    public void setPosition2(final double x, final double y, final double z) {
        this.otherPlayerMPX = x;
        this.otherPlayerMPY = y;
        this.otherPlayerMPZ = z;

        this.otherPlayerMPPosRotationIncrements = 3;
    }
}
