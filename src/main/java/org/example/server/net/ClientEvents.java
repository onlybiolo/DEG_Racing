package org.example.server.net;

/** Callback verso il server, invocate dai thread client. Non devono toccare la simulazione. */
public interface ClientEvents {

    /**
     * Il client ha inviato un HELLO valido. Ritorna false se il client va scartato
     * (es. nickname già in uso); in tal caso l'errore è già stato inviato alla sessione.
     */
    boolean onIdentified(ClientSession session, String nickname);

    /** Il client si è disconnesso (per EOF, errore di rete, BYE o protocollo non valido). */
    void onDisconnected(ClientSession session);
}
