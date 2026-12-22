package org.example.server.track;

/**
 * Proprietà di un tipo di superficie.
 * @param id           identificativo nella tilemap (int[][])
 * @param solid        true = muro, non attraversabile
 * @param speedFactor  moltiplicatore della velocità massima (0..1 tipicamente)
 * @param gripFactor   moltiplicatore del grip laterale (basso = più drift)
 * @param extraDrag    attrito aggiuntivo (1/s) oltre a quello base
 * @param bounce       restituzione in caso di urto (0 = nessun rimbalzo)
 */
public record TileType(int id, String name, boolean solid,
                       double speedFactor, double gripFactor, double extraDrag, double bounce) {}
