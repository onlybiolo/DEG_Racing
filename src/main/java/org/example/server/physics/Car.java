package org.example.server.physics;

import java.util.Objects;

/**
 * Stato fisico di un'auto. Velocità memorizzata nel sistema locale dell'auto:
 * {@code forwardSpeed} lungo il muso, {@code lateralSpeed} perpendicolare (inerzia / drift).
 * <p>
 * Le mutazioni sono riservate al Game Loop (via {@link CarPhysics} e {@link CollisionResolver}).
 */
public final class Car {

    private final int playerId;
    private final CarStats stats;

    private double x;
    private double y;
    /** Radianti. 0 = muso verso +X; crescente = rotazione oraria a schermo (asse Y verso il basso). */
    private double angle;
    private double forwardSpeed;
    private double lateralSpeed;

    public Car(int playerId, CarStats stats, double x, double y, double angle) {
        this.playerId = playerId;
        this.stats = Objects.requireNonNull(stats, "stats");
        this.x = x;
        this.y = y;
        this.angle = angle;
    }

    public int getPlayerId() { return playerId; }
    public CarStats getStats() { return stats; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getAngle() { return angle; }
    public double getForwardSpeed() { return forwardSpeed; }
    public double getLateralSpeed() { return lateralSpeed; }

    public void setPosition(double x, double y) { this.x = x; this.y = y; }
    public void setAngle(double angle) { this.angle = angle; }
    public void setForwardSpeed(double v) { this.forwardSpeed = v; }
    public void setLateralSpeed(double v) { this.lateralSpeed = v; }

    /** Componente X della velocità nel mondo. */
    public double getWorldVx() {
        return forwardSpeed * Math.cos(angle) - lateralSpeed * Math.sin(angle);
    }

    /** Componente Y della velocità nel mondo. */
    public double getWorldVy() {
        return forwardSpeed * Math.sin(angle) + lateralSpeed * Math.cos(angle);
    }

    /** Imposta la velocità a partire dalle componenti nel mondo (proiezione sul sistema dell'auto). */
    public void setWorldVelocity(double vx, double vy) {
        double c = Math.cos(angle);
        double s = Math.sin(angle);
        this.forwardSpeed = vx * c + vy * s;
        this.lateralSpeed = -vx * s + vy * c;
    }
}
