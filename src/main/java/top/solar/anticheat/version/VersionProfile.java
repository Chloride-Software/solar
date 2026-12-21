package top.solar.anticheat.version;

import com.github.retrooper.packetevents.manager.server.ServerVersion;
import com.github.retrooper.packetevents.protocol.player.ClientVersion;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

@Getter
@ToString
@RequiredArgsConstructor
public final class VersionProfile {
    private final ClientVersion client;
    private final ServerVersion server;

    public boolean isLegacyClient() {
        return this.client != ClientVersion.UNKNOWN && this.client.isOlderThanOrEquals(ClientVersion.V_1_8);
    }

    public boolean supports(final ProtocolSupport support) {
        return support == ProtocolSupport.ALL || this.isLegacyClient();
    }

    public boolean usesTeleportConfirm() {
        return this.client != ClientVersion.UNKNOWN && this.client.isNewerThanOrEquals(ClientVersion.V_1_9);
    }

    public boolean serverUsesPingPong() {
        return this.server.isNewerThanOrEquals(ServerVersion.V_1_17);
    }
}
