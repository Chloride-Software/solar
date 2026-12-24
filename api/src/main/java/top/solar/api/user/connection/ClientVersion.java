package top.solar.api.user.connection;

public interface ClientVersion {
    int protocolVersion();

    /**
     * Release name, for example "1.8".
     */
    String name();

    /**
     * What the client calls itself. Clients can send anything here.
     */
    String brand();
}
