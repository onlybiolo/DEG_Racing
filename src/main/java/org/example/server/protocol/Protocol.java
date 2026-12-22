package org.example.server.protocol;

/**
 * Costanti del protocollo di rete condiviso con DEV 3 (Client, Rendering & UI).
 * Specifica completa: {@code docs/PROTOCOL.md}.
 */
public final class Protocol {

    private Protocol() {}

    public static final int PROTOCOL_VERSION = 1;

    public static final String FIELD_SEP = "|";
    public static final String VALUE_SEP = ",";
    public static final String ENTRY_SEP = ";";
    public static final String LINE_END = "\n";

    public static final int MAX_LINE_LENGTH = 256;
    public static final String NICKNAME_REGEX = "[A-Za-z0-9_-]{1,16}";

    // Client -> Server
    public static final String CMD_HELLO = "HELLO";
    public static final String CMD_INPUT = "INPUT";
    public static final String CMD_BYE = "BYE";

    // Server -> Client
    public static final String CMD_WELCOME = "WELCOME";
    public static final String CMD_STATE = "STATE";
    public static final String CMD_PLAYER_JOINED = "PLAYER_JOINED";
    public static final String CMD_PLAYER_LEFT = "PLAYER_LEFT";
    public static final String CMD_ERROR = "ERROR";

    // Codici di errore
    public static final String ERR_MALFORMED = "MALFORMED";
    public static final String ERR_NOT_IDENTIFIED = "NOT_IDENTIFIED";
    public static final String ERR_UNSUPPORTED_VERSION = "UNSUPPORTED_VERSION";
    public static final String ERR_NICKNAME_TAKEN = "NICKNAME_TAKEN";
    public static final String ERR_SERVER_FULL = "SERVER_FULL";
}
