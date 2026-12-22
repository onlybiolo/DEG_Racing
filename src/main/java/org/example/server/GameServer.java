package org.example.server;

import org.example.server.db.CarRepository;
import org.example.server.db.RaceResultRepository;
import org.example.server.db.TrackRepository;
import org.example.server.game.GameLoop;
import org.example.server.game.GameState;
import org.example.server.net.ClientEvents;
import org.example.server.net.ClientHandler;
import org.example.server.net.ClientSession;
import org.example.server.physics.CarPhysics;
import org.example.server.physics.CarStats;
import org.example.server.protocol.ServerMessages;
import org.example.server.track.TrackData;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.example.server.protocol.Protocol.ERR_NICKNAME_TAKEN;
import static org.example.server.protocol.Protocol.ERR_SERVER_FULL;
import static org.example.server.protocol.Protocol.LINE_END;

/**
 * Server TCP: accetta connessioni, gestisce il registro dei client e avvia il Game Loop.
 * Non modifica mai lo stato di gioco direttamente: passa dal {@link GameLoop}.
 */
public final class GameServer implements ClientEvents {

    private static final Logger LOG = System.getLogger(GameServer.class.getName());

    private final ServerConfig config;
    private final GameLoop loop;
    private final RaceResultRepository results;

    private final ExecutorService pool = Executors.newCachedThreadPool();
    private final Map<Integer, ClientSession> sessions = new ConcurrentHashMap<>();
    private final Set<String> nicknames = ConcurrentHashMap.newKeySet();
    private final AtomicInteger activeConnections = new AtomicInteger();
    private final AtomicInteger nextPlayerId = new AtomicInteger(1);

    private volatile boolean running;
    private ServerSocket serverSocket;

    public GameServer(ServerConfig config, CarRepository cars, TrackRepository tracks, RaceResultRepository results) {
        this.config = config;
        this.results = results;

        CarStats carStats = cars.findCar(config.defaultCarId())
                .orElseThrow(() -> new IllegalStateException("auto non trovata: " + config.defaultCarId()));
        TrackData track = tracks.loadTrack(config.trackId())
                .orElseThrow(() -> new IllegalStateException("pista non trovata: " + config.trackId()));

        GameState state = new GameState(track, carStats, new CarPhysics(), config.inputTimeoutMillis());
        this.loop = new GameLoop(state, config.tickRateHz(), this::broadcast);
    }

    public void start() throws IOException {
        if (running) throw new IllegalStateException("server già avviato");
        serverSocket = new ServerSocket(config.port());
        running = true;
        loop.start();
        pool.submit(this::acceptLoop);
        LOG.log(Level.INFO, "Server avviato sulla porta {0}, max {1} giocatori, {2} Hz",
                String.valueOf(config.port()), String.valueOf(config.maxPlayers()), String.valueOf(config.tickRateHz()));
    }

    public void stop() {
        if (!running) return;
        running = false;
        loop.stop();
        closeQuietly(serverSocket);
        sessions.values().forEach(ClientSession::forceClose);
        pool.shutdownNow();
        LOG.log(Level.INFO, "Server fermato");
    }

    private void acceptLoop() {
        while (running) {
            try {
                Socket socket = serverSocket.accept();
                socket.setTcpNoDelay(true);

                // Riserva lo slot in modo atomico: niente race sul limite di giocatori.
                if (activeConnections.incrementAndGet() > config.maxPlayers()) {
                    activeConnections.decrementAndGet();
                    rejectFull(socket);
                    continue;
                }

                ClientSession session = new ClientSession(nextPlayerId.getAndIncrement(), socket);
                sessions.put(session.getPlayerId(), session);
                pool.submit(session::runWriter);
                pool.submit(new ClientHandler(session, this, config.helloTimeoutMillis()));
                LOG.log(Level.INFO, "Connessione da {0} (id {1})",
                        socket.getRemoteSocketAddress(), session.getPlayerId());
            } catch (IOException e) {
                if (running) LOG.log(Level.WARNING, "accept fallita: {0}", e.getMessage());
            }
        }
    }

    private void rejectFull(Socket socket) {
        try (socket; Writer w = new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8)) {
            w.write(ServerMessages.error(ERR_SERVER_FULL, "server pieno") + LINE_END);
            w.flush();
        } catch (IOException ignored) {
            // il client se ne è già andato: nulla da fare
        }
        LOG.log(Level.INFO, "Connessione rifiutata: server pieno");
    }

    /** Inoltra una riga a tutti i giocatori già identificati. Non bloccante. */
    private void broadcast(String line) {
        for (ClientSession s : sessions.values()) {
            if (s.isIdentified()) s.send(line);
        }
    }

    // ---- ClientEvents: chiamati dai thread client (mai dal game loop) ----

    @Override
    public boolean onIdentified(ClientSession session, String nickname) {
        if (!nicknames.add(nickname)) {
            session.send(ServerMessages.error(ERR_NICKNAME_TAKEN, "nickname già in uso"));
            return false;
        }
        session.setNickname(nickname);
        session.send(ServerMessages.welcome(session.getPlayerId(), config.tickRateHz()));
        session.markIdentified(); // da qui in poi il client riceve STATE; WELCOME è già in coda
        loop.joinPlayer(session.getPlayerId(), nickname, session.inputSupplier());
        return true;
    }

    @Override
    public void onDisconnected(ClientSession session) {
        sessions.remove(session.getPlayerId());
        activeConnections.decrementAndGet();
        String nick = session.getNickname();
        if (nick != null) {
            nicknames.remove(nick);
            loop.leavePlayer(session.getPlayerId());
        }
        session.close();
        LOG.log(Level.INFO, "Client {0} disconnesso", session.getPlayerId());
    }

    private static void closeQuietly(ServerSocket s) {
        if (s == null) return;
        try { s.close(); } catch (IOException ignored) { }
    }
}
