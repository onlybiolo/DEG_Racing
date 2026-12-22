package org.example.server.net;

import org.example.server.game.InputState;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/**
 * Stato di un singolo client connesso. Thread-safe.
 * <ul>
 *   <li>Input: l'ultimo stato tasti è scritto dal thread reader e letto dal game loop
 *       tramite {@link AtomicReference} (nessun lock, nessuna attesa).</li>
 *   <li>Output: coda limitata con politica latest-wins. Il game loop non blocca mai:
 *       se la coda è piena scarta il messaggio più vecchio. Solo il thread writer scrive sul socket.</li>
 * </ul>
 */
public final class ClientSession {

    private static final int OUTBOUND_CAPACITY = 64;
    private static final String CLOSE_SIGNAL = new String("__CLOSE__"); // confronto per identità

    private final int playerId;
    private final Socket socket;
    private final BlockingQueue<String> outbound = new ArrayBlockingQueue<>(OUTBOUND_CAPACITY);
    private final AtomicReference<InputState> input = new AtomicReference<>();

    private volatile String nickname;
    private volatile boolean identified;
    private volatile boolean closed;

    /** Usato solo dal thread reader: ordina i pacchetti INPUT per seq. */
    private long lastInputSeq = -1;

    public ClientSession(int playerId, Socket socket) {
        this.playerId = playerId;
        this.socket = socket;
    }

    public int getPlayerId() { return playerId; }

    public Socket getSocket() { return socket; }

    public String getNickname() { return nickname; }

    public void setNickname(String nickname) { this.nickname = nickname; }

    public boolean isIdentified() { return identified; }

    public void markIdentified() { identified = true; }

    public Supplier<InputState> inputSupplier() { return input::get; }

    /** Accoda una riga da inviare. Non bloccante. */
    public void send(String line) {
        if (closed) return;
        enqueueLatestWins(line);
    }

    /** Chiamato dal thread reader. Ignora pacchetti con seq non crescente (duplicati o fuori ordine). */
    void offerInput(long seq, boolean w, boolean a, boolean s, boolean d) {
        if (seq <= lastInputSeq) return;
        lastInputSeq = seq;
        input.set(new InputState(seq, w, a, s, d, System.nanoTime()));
    }

    /** Ciclo del thread writer: unico punto che scrive sul socket. */
    public void runWriter() {
        try {
            BufferedWriter out = new BufferedWriter(
                    new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
            while (true) {
                String line = outbound.take();
                if (line == CLOSE_SIGNAL) break;
                out.write(line);
                out.write('\n');
                out.flush();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IOException e) {
            // socket chiuso dal client o da noi: la sessione termina
        } finally {
            forceClose();
        }
    }

    /** Chiusura graduale: i messaggi già in coda vengono scritti, poi il writer chiude il socket. */
    public void close() {
        if (closed) return;
        closed = true;
        enqueueForce(CLOSE_SIGNAL);
    }

    /** Chiusura immediata del socket (usata allo shutdown del server). */
    public void forceClose() {
        closed = true;
        try { socket.close(); } catch (IOException ignored) { }
    }

    private void enqueueLatestWins(String line) {
        enqueueForce(line);
    }

    /** Inserisce il messaggio; se la coda è piena scarta il più vecchio finché non entra. */
    private void enqueueForce(String line) {
        while (!outbound.offer(line)) {
            outbound.poll();
        }
    }
}
