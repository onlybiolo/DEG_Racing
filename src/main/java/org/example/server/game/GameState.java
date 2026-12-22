package org.example.server.game;

import org.example.server.physics.Car;
import org.example.server.physics.CarInput;
import org.example.server.physics.CarPhysics;
import org.example.server.physics.CarStats;
import org.example.server.track.SpawnPoint;
import org.example.server.track.TrackData;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Stato della partita. <b>Accesso riservato al thread del Game Loop</b>: non è thread-safe
 * e non deve essere letto o modificato dai thread client.
 */
public final class GameState {

    private record PlayerSlot(String nickname, Car car, Supplier<InputState> input) {}

    private final TrackData track;
    private final CarStats defaultCarStats;
    private final CarPhysics physics;
    private final long inputTimeoutNanos;
    private final Map<Integer, PlayerSlot> players = new LinkedHashMap<>();

    public GameState(TrackData track, CarStats defaultCarStats, CarPhysics physics, long inputTimeoutMillis) {
        this.track = Objects.requireNonNull(track, "track");
        this.defaultCarStats = Objects.requireNonNull(defaultCarStats, "defaultCarStats");
        this.physics = Objects.requireNonNull(physics, "physics");
        this.inputTimeoutNanos = inputTimeoutMillis * 1_000_000L;
    }

    /** Crea l'auto del giocatore nella prima posizione di partenza libera (round-robin). */
    public Car addPlayer(int playerId, String nickname, Supplier<InputState> input) {
        if (players.containsKey(playerId)) throw new IllegalStateException("giocatore già presente: " + playerId);
        List<SpawnPoint> spawns = track.spawns();
        SpawnPoint sp = spawns.get(players.size() % spawns.size());
        Car car = new Car(playerId, defaultCarStats, sp.x(), sp.y(), sp.angle());
        players.put(playerId, new PlayerSlot(nickname, car, input));
        return car;
    }

    /** @return true se il giocatore era presente e rimosso. */
    public boolean removePlayer(int playerId) {
        return players.remove(playerId) != null;
    }

    /** Snapshot delle auto per la serializzazione. */
    public List<Car> getCars() {
        List<Car> cars = new ArrayList<>(players.size());
        for (PlayerSlot p : players.values()) cars.add(p.car());
        return cars;
    }

    /** Avanza la simulazione di {@code dt} secondi. */
    public void step(double dt, long nowNanos) {
        for (PlayerSlot p : players.values()) {
            physics.step(p.car(), toCarInput(p.input().get(), nowNanos), track.map(), dt);
        }
    }

    private CarInput toCarInput(InputState in, long nowNanos) {
        // Input scaduto (client muto o disconnesso a metà) = tasti rilasciati.
        if (in == null || nowNanos - in.receivedAtNanos() > inputTimeoutNanos) return CarInput.NEUTRAL;
        return new CarInput(in.w(), in.s(), in.a(), in.d());
    }

    public int getPlayerCount() { return players.size(); }
}
