package org.example.server.db;

import java.time.Instant;
import java.util.List;

/**
 * BOZZA del risultato di gara. Da concordare con DEV 2 prima di usarlo in produzione.
 */
public record RaceResult(String trackId, Instant endedAt, List<Entry> entries) {

    /** @param position posizione finale, 1 = vincitore */
    public record Entry(int playerId, String nickname, int position) {}
}
