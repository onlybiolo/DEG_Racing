package org.example.server.game;

/**
 * Ultimo stato tasti ricevuto da un client.
 * @param seq             numero di sequenza del pacchetto INPUT
 * @param receivedAtNanos istante di ricezione ({@code System.nanoTime()}), usato per il timeout
 */
public record InputState(long seq, boolean w, boolean a, boolean s, boolean d, long receivedAtNanos) {}
