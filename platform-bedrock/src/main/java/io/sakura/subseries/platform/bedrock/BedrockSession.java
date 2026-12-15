package io.sakura.subseries.platform.bedrock;

/**
 * What a Bedrock host must provide: a way to send a payload, and a way for the client to read
 * game state. The bridge above stays free of packet bytes on purpose.
 */
public interface BedrockSession {

    /** Sends a named payload to the host. */
    void send(String channel, String payload);

    /** Ticks the client once. The host calls this from its own game loop. */
    default void tick() {
    }

    /** Round trip time in milliseconds. */
    default int ping() {
        return 0;
    }

    /** Client version string, for example "1.21.50". */
    String version();
}
