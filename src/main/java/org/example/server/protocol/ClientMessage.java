package org.example.server.protocol;

/** Messaggi validi inviati dal client al server. */
public sealed interface ClientMessage permits ClientMessage.Hello, ClientMessage.Input, ClientMessage.Bye {

    /** Primo messaggio della connessione: versione del protocollo e nickname. */
    record Hello(int version, String nickname) implements ClientMessage {}

    /** Stato corrente dei tasti. seq cresce a ogni invio. */
    record Input(long seq, boolean w, boolean a, boolean s, boolean d) implements ClientMessage {}

    /** Chiusura volontaria. */
    record Bye() implements ClientMessage {}
}
