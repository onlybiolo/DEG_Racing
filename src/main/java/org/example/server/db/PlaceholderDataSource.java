package org.example.server.db;

import org.example.server.physics.CarStats;
import org.example.server.track.SpawnPoint;
import org.example.server.track.TileRegistry;
import org.example.server.track.Tilemap;
import org.example.server.track.TrackData;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.List;
import java.util.Optional;

/**
 * PLACEHOLDER in memoria, da sostituire con l'implementazione di DEV 2.
 * Fornisce una pista demo e un'auto di riserva, così il server è eseguibile da solo.
 */
public final class PlaceholderDataSource implements CarRepository, TrackRepository, RaceResultRepository {

    private static final Logger LOG = System.getLogger(PlaceholderDataSource.class.getName());
    private static final int TILE_SIZE = 32;

    /** 0 = erba, 1 = muro. Pista demo: bordo di muro, un ostacolo al centro. */
    private static final int[][] DEMO_MAP = {
            {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1},
            {1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1},
            {1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1},
            {1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1},
            {1,0,0,0,0,0,0,0,1,1,1,1,0,0,0,0,0,0,0,1},
            {1,0,0,0,0,0,0,0,1,1,1,1,0,0,0,0,0,0,0,1},
            {1,0,0,0,0,0,0,0,1,1,1,1,0,0,0,0,0,0,0,1},
            {1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1},
            {1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1},
            {1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1},
            {1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1},
            {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1},
    };

    @Override
    public Optional<CarStats> findCar(String carId) {
        return loadAvailableCars().stream().filter(c -> c.id().equals(carId)).findFirst();
    }

    @Override
    public List<CarStats> loadAvailableCars() {
        return List.of(CarStats.defaultArcade());
    }

    @Override
    public Optional<TrackData> loadTrack(String trackId) {
        if (!"default".equals(trackId)) return Optional.empty();
        Tilemap map = new Tilemap(DEMO_MAP, TILE_SIZE, TileRegistry.defaults());
        List<SpawnPoint> spawns = List.of(
                spawnAt(2, 2), spawnAt(4, 2), spawnAt(2, 4), spawnAt(4, 4));
        return Optional.of(new TrackData("default", "Pista demo", map, spawns));
    }

    @Override
    public void saveRaceResult(RaceResult result) {
        LOG.log(Level.INFO, "placeholder: risultato gara non salvato (pista {0})", result.trackId());
    }

    /** Centro della cella (col,row), angolo 0 = verso destra. */
    private static SpawnPoint spawnAt(int col, int row) {
        return new SpawnPoint(col * TILE_SIZE + TILE_SIZE / 2.0, row * TILE_SIZE + TILE_SIZE / 2.0, 0.0);
    }
}
