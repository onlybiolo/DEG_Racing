package org.example.server.physics;

import org.example.server.track.TileType;
import org.example.server.track.Tilemap;

/**
 * Motore fisico top-down arcade.
 * <p>
 * Modello: velocità longitudinale + velocità laterale nel sistema dell'auto. La rotazione trasferisce
 * inerzia (il vettore velocità nel mondo tende a mantenersi), il grip laterale della superficie
 * smorza lo scivolamento. Su erba: meno velocità massima, più attrito, grip ridotto → drift.
 * <p>
 * Integrazione in sotto-passi per evitare il tunneling attraverso i muri.
 */
public final class CarPhysics {

    static final double BASE_DRAG = 0.30;               // 1/s, attrito viscoso sempre attivo
    static final double STEER_FULL_SPEED_RATIO = 0.35;  // lo sterzo è completo da questa frazione di maxSpeed
    static final double STOP_EPSILON = 0.5;             // px/s, sotto questa soglia la velocità si azzera
    static final double MAX_LATERAL_SPEED = 220.0;      // px/s
    static final int SUBSTEPS = 4;

    /**
     * Avanza l'auto di {@code dt} secondi. Va chiamato solo dal Game Loop.
     */
    public void step(Car car, CarInput in, Tilemap map, double dt) {
        double h = dt / SUBSTEPS;
        for (int i = 0; i < SUBSTEPS; i++) {
            integrate(car, in, map, h);
            CollisionResolver.resolve(car, map);
        }
    }

    private static void integrate(Car car, CarInput in, Tilemap map, double dt) {
        CarStats st = car.getStats();
        TileType surface = map.typeAt(car.getX(), car.getY());
        double maxFwd = st.maxSpeed() * surface.speedFactor();
        double maxRev = st.reverseMaxSpeed() * surface.speedFactor();

        // 1. Longitudinale: acceleratore, freno/retromarcia, attrito viscoso
        double v = car.getForwardSpeed();
        if (in.throttle() && !in.brake()) {
            v += st.acceleration() * dt;
        } else if (in.brake() && !in.throttle()) {
            v -= (v > STOP_EPSILON ? st.brakeDeceleration() : st.reverseAcceleration()) * dt;
        }
        v *= Math.exp(-(BASE_DRAG + surface.extraDrag()) * dt);

        // 2. Sterzo: proporzionale alla velocità, invertito in retromarcia
        double steer = (in.right() ? 1 : 0) - (in.left() ? 1 : 0);
        double speedRatio = Math.min(1.0, Math.abs(v) / (st.maxSpeed() * STEER_FULL_SPEED_RATIO));
        double dTheta = steer * st.steerRate() * speedRatio * Math.signum(v) * dt;

        // 3. Inerzia: durante la rotazione il vettore velocità nel mondo tende a restare fermo.
        //    d(v·f)/dθ = lat, d(v·r)/dθ = -v  →  trasferimento tra componente longitudinale e laterale.
        double lat = car.getLateralSpeed();
        double vNext = v + lat * dTheta;
        double latNext = lat - v * dTheta;

        // 4. Grip laterale della superficie: quanto velocemente lo scivolamento si esaurisce
        latNext *= Math.exp(-st.lateralGrip() * surface.gripFactor() * dt);
        latNext = clamp(latNext, -MAX_LATERAL_SPEED, MAX_LATERAL_SPEED);
        vNext = clamp(vNext, -maxRev, maxFwd);

        boolean coasting = !in.throttle() && !in.brake();
        if (coasting && Math.abs(vNext) < STOP_EPSILON) vNext = 0;
        if (Math.abs(latNext) < STOP_EPSILON) latNext = 0;

        double newAngle = car.getAngle() + dTheta;
        car.setAngle(newAngle);
        car.setForwardSpeed(vNext);
        car.setLateralSpeed(latNext);

        // 5. Integrazione della posizione con l'orientamento aggiornato
        double c = Math.cos(newAngle);
        double s = Math.sin(newAngle);
        double vx = vNext * c - latNext * s;
        double vy = vNext * s + latNext * c;
        car.setPosition(car.getX() + vx * dt, car.getY() + vy * dt);
    }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
}
