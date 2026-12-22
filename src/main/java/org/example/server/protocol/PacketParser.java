package org.example.server.protocol;

import java.util.regex.Pattern;

import static org.example.server.protocol.Protocol.CMD_BYE;
import static org.example.server.protocol.Protocol.CMD_HELLO;
import static org.example.server.protocol.Protocol.CMD_INPUT;
import static org.example.server.protocol.Protocol.ERR_MALFORMED;
import static org.example.server.protocol.Protocol.MAX_LINE_LENGTH;
import static org.example.server.protocol.Protocol.NICKNAME_REGEX;

/** Parser e validatore dei pacchetti client → server. Nessuno stato: thread-safe. */
public final class PacketParser {

    private static final Pattern NICKNAME = Pattern.compile(NICKNAME_REGEX);

    private PacketParser() {}

    public static ClientMessage parse(String line) throws ProtocolException {
        if (line == null || line.isEmpty()) throw malformed("riga vuota");
        if (line.length() > MAX_LINE_LENGTH) throw malformed("riga troppo lunga");

        String[] f = line.split("\\|", -1);
        return switch (f[0]) {
            case CMD_HELLO -> parseHello(f);
            case CMD_INPUT -> parseInput(f);
            case CMD_BYE -> {
                expectFields(f, 1);
                yield new ClientMessage.Bye();
            }
            default -> throw malformed("comando sconosciuto");
        };
    }

    // HELLO|<versione>|<nickname>
    private static ClientMessage parseHello(String[] f) throws ProtocolException {
        expectFields(f, 3);
        int version = parseInt(f[1]);
        if (!NICKNAME.matcher(f[2]).matches()) throw malformed("nickname non valido");
        return new ClientMessage.Hello(version, f[2]);
    }

    // INPUT|<seq>|<w>|<a>|<s>|<d>   con flag 0/1
    private static ClientMessage parseInput(String[] f) throws ProtocolException {
        expectFields(f, 6);
        long seq = parseLong(f[1]);
        if (seq < 0) throw malformed("seq negativo");
        return new ClientMessage.Input(seq, flag(f[2]), flag(f[3]), flag(f[4]), flag(f[5]));
    }

    private static boolean flag(String s) throws ProtocolException {
        return switch (s) {
            case "0" -> false;
            case "1" -> true;
            default -> throw malformed("flag tasto non valido");
        };
    }

    private static void expectFields(String[] f, int expected) throws ProtocolException {
        if (f.length != expected) throw malformed("campi attesi: " + expected + ", ricevuti: " + f.length);
    }

    private static int parseInt(String s) throws ProtocolException {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            throw malformed("numero non valido");
        }
    }

    private static long parseLong(String s) throws ProtocolException {
        try {
            return Long.parseLong(s);
        } catch (NumberFormatException e) {
            throw malformed("numero non valido");
        }
    }

    private static ProtocolException malformed(String detail) {
        return new ProtocolException(ERR_MALFORMED, detail);
    }
}
