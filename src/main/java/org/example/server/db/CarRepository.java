package org.example.server.db;

import org.example.server.physics.CarStats;

import java.util.List;
import java.util.Optional;

/**
 * INTERFACCIA VERSO DEV 2 (Database / Garage). Il server non sa come vengono salvate le auto.
 * Implementazione reale: da fornire da DEV 2. Per ora: {@link PlaceholderDataSource}.
 */
public interface CarRepository {

    /** Statistiche dell'auto con l'id dato. */
    Optional<CarStats> findCar(String carId);

    /** Auto disponibili nel catalogo. */
    List<CarStats> loadAvailableCars();
}
