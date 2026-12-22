package org.example.server.physics;

import java.util.Objects;

/**
 * Parametri prestazionali di un'auto (unità: pixel, secondi, radianti).
 * Valori forniti dal modulo DEV 2 (garage/database) tramite {@code CarRepository}.
 */
public record CarStats(
        String id,
        String name,
        double radius,
        double maxSpeed,
        double acceleration,
        double brakeDeceleration,
        double reverseMaxSpeed,
        double reverseAcceleration,
        double steerRate,
        double lateralGrip
) {
    public CarStats {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        requirePositive(radius, "radius");
        requirePositive(maxSpeed, "maxSpeed");
        requirePositive(acceleration, "acceleration");
        requirePositive(brakeDeceleration, "brakeDeceleration");
        requirePositive(reverseMaxSpeed, "reverseMaxSpeed");
        requirePositive(reverseAcceleration, "reverseAcceleration");
        requirePositive(steerRate, "steerRate");
        requirePositive(lateralGrip, "lateralGrip");
    }

    /** Auto base di riserva, usata finché il database non fornisce il garage. */
    public static CarStats defaultArcade() {
        return new CarStats("default", "Pixel Racer Standard",
                10.0,   // raggio collisione
                260.0,  // velocità massima (px/s)
                160.0,  // accelerazione (px/s²)
                320.0,  // frenata (px/s²)
                90.0,   // velocità massima in retromarcia
                100.0,  // accelerazione in retromarcia
                2.6,    // velocità di sterzata (rad/s)
                12.0);  // grip laterale (1/s): basso = più drift
    }

    private static void requirePositive(double value, String field) {
        if (!(value > 0)) throw new IllegalArgumentException(field + " deve essere > 0: " + value);
    }
}
