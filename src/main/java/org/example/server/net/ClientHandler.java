package org.example.server.net;

import org.example.server.protocol.ClientMessage;
import org.example.server.protocol.PacketParser;
import org.example.server.protocol.ProtocolException;
import org.example.server.protocol.ServerMessages;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.nio.charset.StandardCharsets;

import static org.example.server.protocol.Protocol.ERR_MALFORMED;
import static org.example.server.protocol.Protocol.ERR_NOT_IDENTIFIED;
import static org.example.server.protocol.Protocol.ERR_UNSUPPORTED_VERSION;
import static org.example.server.protocol.Protocol.MAX_LINE_LENGTH;
import static org.example.server.protocol.Protocol.PROTOCOL_VERSION;

/**
 * Thread reader di un client: handshake HELLO, poi lettura di INPUT/BYE.
 * Non modifica lo stato di gioco: deposita solo l'input nella sessione.
 */
public final class ClientHandler implements Runnable {

    private static final Logger LOG = System.getLogger(ClientHandler.class.getName());
    private static final int MAX_MALFORMED_MESSAGES = 10;

    private final ClientSession session;
    private final ClientEvents events;
    private final int helloTimeoutMillis;

    public ClientHandler(ClientSession session, ClientEvents events, int helloTimeoutMillis) {
        this.session = session;
        this.events = events;
        this.helloTimeoutMillis = helloTimeoutMillis;
    }

    @Override
    public void run() {
        try {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(session.getSocket().getInputStream(), StandardCharsets.UTF_8));

            session.getSocket().setSoTimeout(helloTimeoutMillis);
            if (!handshake(in)) return;
            session.getSocket().setSoTimeout(0);

            readLoop(in);
        } catch (IOException e) {
            LOG.log(Level.DEBUG, "Client {0}: errore di rete: {1}", session.getPlayerId(), e.getMessage());
        } finally {
            events.onDisconnected(session);
        }
    }

    /** Ritorna true se il client è identificato correttamente. */
    private boolean handshake(BufferedReader in) throws IOException {
        String line = readBoundedLine(in);
        if (line == null) return false;

        ClientMessage msg;
        try {
            msg = PacketParser.parse(line);
        } catch (ProtocolException e) {
            session.send(ServerMessages.error(e.code(), e.getMessage()));
            return false;
        }

        if (!(msg instanceof ClientMessage.Hello hello)) {
            session.send(ServerMessages.error(ERR_NOT_IDENTIFIED, "attesa HELLO come primo messaggio"));
            return false;
        }
        if (hello.version() != PROTOCOL_VERSION) {
            session.send(ServerMessages.error(ERR_UNSUPPORTED_VERSION,
                    "versione supportata: " + PROTOCOL_VERSION));
            return false;
        }
        return events.onIdentified(session, hello.nickname());
    }

    private void readLoop(BufferedReader in) throws IOException {
        int malformed = 0;
        while (true) {
            String line = readBoundedLine(in);
            if (line == null) return; // EOF

            try {
                ClientMessage msg = PacketParser.parse(line);
                switch (msg) {
                    case ClientMessage.Input input ->
                            session.offerInput(input.seq(), input.w(), input.a(), input.s(), input.d());
                    case ClientMessage.Bye bye -> { return; }
                    case ClientMessage.Hello hello ->
                            session.send(ServerMessages.error(ERR_MALFORMED, "HELLO già ricevuto"));
                }
            } catch (ProtocolException e) {
                session.send(ServerMessages.error(e.code(), e.getMessage()));
                if (++malformed >= MAX_MALFORMED_MESSAGES) {
                    LOG.log(Level.WARNING, "Client {0}: troppi messaggi malformati, disconnessione",
                            session.getPlayerId());
                    return;
                }
            }
        }
    }

    /**
     * Legge una riga terminata da '\n' con limite di lunghezza, per evitare che un client
     * esaurisca la memoria inviando una riga senza fine. Ritorna null su EOF.
     */
    private static String readBoundedLine(BufferedReader in) throws IOException {
        StringBuilder sb = new StringBuilder(64);
        int c;
        while ((c = in.read()) != -1) {
            if (c == '\n') return sb.toString();
            if (c == '\r') continue;
            if (sb.length() >= MAX_LINE_LENGTH) {
                throw new IOException("riga oltre " + MAX_LINE_LENGTH + " caratteri");
            }
            sb.append((char) c);
        }
        return null;
    }
}
