package org.example.server.track;

import java.util.HashMap;
import java.util.Map;

/**
 * Registro dei tipi di tile. Costruito una volta all'avvio e poi immutabile (thread-safe in lettura).
 * Per aggiungere una superficie: creare un {@link TileType} con un nuovo id e registrarlo qui.
 */
public final class TileRegistry {

    public static final TileType GRASS = new TileType(0, "erba", false, 0.55, 0.45, 1.2, 0.0);
    public static final TileType WALL = new TileType(1, "muro", true, 1.0, 1.0, 0.0, 0.35);
    /** Tile virtuale per le celle fuori dalla mappa: sempre solido. */
    public static final TileType OUT_OF_BOUNDS = new TileType(-1, "fuori-mappa", true, 1.0, 1.0, 0.0, 0.35);

    private final Map<Integer, TileType> types;

    private TileRegistry(Map<Integer, TileType> types) {
        this.types = Map.copyOf(types);
    }

    public static TileRegistry of(TileType... list) {
        Map<Integer, TileType> map = new HashMap<>();
        for (TileType t : list) {
            if (t.id() < 0) throw new IllegalArgumentException("id tile non valido: " + t.id());
            if (map.put(t.id(), t) != null) throw new IllegalArgumentException("id tile duplicato: " + t.id());
        }
        return new TileRegistry(map);
    }

    /** Registro di base: erba e muro. */
    public static TileRegistry defaults() {
        return of(GRASS, WALL);
    }

    public boolean contains(int id) { return types.containsKey(id); }

    public TileType get(int id) {
        TileType t = types.get(id);
        if (t == null) throw new IllegalArgumentException("tile id sconosciuto: " + id);
        return t;
    }

    public TileType outOfBounds() { return OUT_OF_BOUNDS; }
}
