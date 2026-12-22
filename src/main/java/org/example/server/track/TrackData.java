package org.example.server.track;

import java.util.List;
import java.util.Objects;

/**
 * Pista caricata pronta per una partita.
 * @param id      identificativo (chiave nel database di DEV 2)
 * @param name    nome visualizzato
 * @param map     tilemap di gara
 * @param spawns  posizioni di partenza, almeno una
 */
public record TrackData(String id, String name, Tilemap map, List<SpawnPoint> spawns) {

    public TrackData {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(map, "map");
        spawns = List.copyOf(Objects.requireNonNull(spawns, "spawns"));
        if (spawns.isEmpty()) throw new IllegalArgumentException("la pista deve avere almeno un punto di partenza");
    }
}
