package org.example.server.game;

import org.example.server.protocol.ServerMessages;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Game Loop autoritativo a frequenza fissa.
 * <p>
 * Ad ogni tick: (1) esegue i comandi in coda (join/leave), (2) avanza la fisica con dt fisso,
 * (3) serializza lo stato e lo passa al broadcaster. Il dt è costante, quindi la simulazione
 * non dipende dal rendering né dalla latenza dei client.
 * <p>
 * È l'unico thread che modifica {@link GameState}.
 */
public final class GameLoop {

    private static final Logger LOG = System.getLogger(GameLoop.class.getName());

    private final GameState state;
    private final double dt;
    private final long periodNanos;
    private final Consumer<String> broadcaster;
    private final ConcurrentLinkedQueue<Runnable> commands = new ConcurrentLinkedQueue<>();
    private final ScheduledExecutorService scheduler;
    private long tickCounter;

    public GameLoop(GameState state, int tickRateHz, Consumer<String> broadcaster) {
        if (tickRateHz < 1) throw new IllegalArgumentException("tickRateHz");
        this.state = state;
        this.dt = 1.0 / tickRateHz;
        this.periodNanos = 1_000_000_000L / tickRateHz;
        this.broadcaster = broadcaster;
        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> new Thread(r, "game-loop"));
    }

    public void start() {
        scheduler.scheduleAtFixedRate(this::safeTick, 0, periodNanos, TimeUnit.NANOSECONDS);
    }

    public void stop() {
        scheduler.shutdownNow();
    }

    /** Thread-safe. Il giocatore entra nella partita al prossimo tick. */
    public void joinPlayer(int playerId, String nickname, Supplier<InputState> input) {
        commands.add(() -> {
            state.addPlayer(playerId, nickname, input);
            broadcaster.accept(ServerMessages.playerJoined(playerId, nickname));
        });
    }

    /** Thread-safe. Il giocatore esce dalla partita al prossimo tick. */
    public void leavePlayer(int playerId) {
        commands.add(() -> {
            if (state.removePlayer(playerId)) {
                broadcaster.accept(ServerMessages.playerLeft(playerId));
            }
        });
    }

    /**
     * ScheduledExecutorService sopprime le esecuzioni successive se un task lancia un'eccezione:
     * per questo ogni tick è protetto.
     */
    private void safeTick() {
        try {
            tick();
        } catch (Throwable t) {
            LOG.log(Level.ERROR, "errore nel tick " + tickCounter, t);
        }
    }

    void tick() {
        drainCommands();
        state.step(dt, System.nanoTime());
        tickCounter++;
        broadcaster.accept(ServerMessages.state(tickCounter, state.getCars()));
    }

    private void drainCommands() {
        Runnable cmd;
        while ((cmd = commands.poll()) != null) {
            try {
                cmd.run();
            } catch (RuntimeException e) {
                LOG.log(Level.WARNING, "comando di gioco fallito", e);
            }
        }
    }
}
