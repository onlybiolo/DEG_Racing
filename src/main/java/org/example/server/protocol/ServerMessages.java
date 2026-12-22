package org.example.server.protocol;

import org.example.server.physics.Car;

import java.util.Collection;
import java.util.Locale;

import static org.example.server.protocol.Protocol.CMD_ERROR;
import static org.example.server.protocol.Protocol.CMD_PLAYER_JOINED;
import static org.example.server.protocol.Protocol.CMD_PLAYER_LEFT;
import static org.example.server.protocol.Protocol.CMD_STATE;
import static org.example.server.protocol.Protocol.CMD_WELCOME;
import static org.example.server.protocol.Protocol.ENTRY_SEP;
import static org.example.server.protocol.Protocol.FIELD_SEP;
import static org.example.server.protocol.Protocol.PROTOCOL_VERSION;
import static org.example.server.protocol.Protocol.VALUE_SEP;

/**
 * Serializzazione dei messaggi server → client. Le righe sono senza terminatore:
 * l'aggiunta di {@link Protocol#LINE_END} è responsabilità del writer.
 * Formattazione numerica sempre con {@link Locale#ROOT}: con locale italiano il separatore decimale sarebbe la virgola.
 */
public final class ServerMessages {

    private ServerMessages() {}

    /** WELCOME|<playerId>|<versione>|<tickRateHz> */
    public static String welcome(int playerId, int tickRateHz) {
        return join(CMD_WELCOME, str(playerId), str(PROTOCOL_VERSION), str(tickRateHz));
    }

    /** ERROR|<codice>|<dettaglio> */
    public static String error(String code, String detail) {
        return join(CMD_ERROR, code, sanitize(detail));
    }

    /** PLAYER_JOINED|<playerId>|<nickname> */
    public static String playerJoined(int playerId, String nickname) {
        return join(CMD_PLAYER_JOINED, str(playerId), nickname);
    }

    /** PLAYER_LEFT|<playerId> */
    public static String playerLeft(int playerId) {
        return join(CMD_PLAYER_LEFT, str(playerId));
    }

    /**
     * STATE|<tick>|<id>,<x>,<y>,<angolo>;<id>,<x>,<y>,<angolo>;...
     * Lista vuota: {@code STATE|<tick>|}.
     */
    public static String state(long tick, Collection<Car> cars) {
        StringBuilder sb = new StringBuilder(32 + cars.size() * 32);
        sb.append(CMD_STATE).append(FIELD_SEP).append(tick).append(FIELD_SEP);
        boolean first = true;
        for (Car c : cars) {
            if (!first) sb.append(ENTRY_SEP);
            first = false;
            sb.append(c.getPlayerId()).append(VALUE_SEP)
              .append(String.format(Locale.ROOT, "%.2f", c.getX())).append(VALUE_SEP)
              .append(String.format(Locale.ROOT, "%.2f", c.getY())).append(VALUE_SEP)
              .append(String.format(Locale.ROOT, "%.4f", c.getAngle()));
        }
        return sb.toString();
    }

    private static String join(String... parts) {
        return String.join(FIELD_SEP, parts);
    }

    private static String str(int v) {
        return Integer.toString(v);
    }

    /** Rimuove i separatori e gli a-capo dal testo libero, per non rompere il framing. */
    private static String sanitize(String s) {
        return s == null ? "" : s.replace(FIELD_SEP, "/").replace("\n", " ").replace("\r", " ");
    }
}
