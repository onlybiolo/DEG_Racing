package org.example.server.db;

/**
 * INTERFACCIA VERSO DEV 2. Salvataggio dei risultati al termine della gara.
 * Non ancora invocata: la logica di fine gara (giri, traguardo) non è nello scope attuale.
 */
public interface RaceResultRepository {

    void saveRaceResult(RaceResult result);
}
