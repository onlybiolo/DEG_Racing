package org.example.server.protocol;

/** Messaggio di rete non valido. {@link #code()} è il codice ERR_* da inviare al client. */
public final class ProtocolException extends Exception {

    private static final long serialVersionUID = 1L;
    private final String code;

    public ProtocolException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String code() { return code; }
}
