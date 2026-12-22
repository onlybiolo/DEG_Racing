package org.example.server;

import java.util.Objects;

/** Parametri di avvio del server. Immutabile e validato alla costruzione. */
public record ServerConfig(
        int port,
        int maxPlayers,
        int tickRateHz,
        String trackId,
        String defaultCarId,
        long inputTimeoutMillis,
        int helloTimeoutMillis
) {
    public static final int DEFAULT_PORT = 5000;

    public ServerConfig {
        if (port < 1 || port > 65_535) throw new IllegalArgumentException("porta non valida: " + port);
        if (maxPlayers < 1) throw new IllegalArgumentException("maxPlayers deve essere >= 1");
        if (tickRateHz < 1 || tickRateHz > 120) throw new IllegalArgumentException("tickRateHz fuori range: " + tickRateHz);
        if (inputTimeoutMillis < 1) throw new IllegalArgumentException("inputTimeoutMillis deve essere >= 1");
        if (helloTimeoutMillis < 1) throw new IllegalArgumentException("helloTimeoutMillis deve essere >= 1");
        Objects.requireNonNull(trackId, "trackId");
        Objects.requireNonNull(defaultCarId, "defaultCarId");
    }

    public static ServerConfig defaults() {
        return new ServerConfig(DEFAULT_PORT, 8, 30, "default", "default", 300L, 10_000);
    }
}
