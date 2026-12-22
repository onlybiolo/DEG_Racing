package org.example.server.db;

import org.example.server.track.TrackData;

import java.util.Optional;

/**
 * INTERFACCIA VERSO DEV 2. Fornisce piste e relative tilemap già pronte per il server.
 * La conversione dal formato di storage a {@code int[][]} è responsabilità dell'implementazione.
 */
public interface TrackRepository {

    Optional<TrackData> loadTrack(String trackId);
}
