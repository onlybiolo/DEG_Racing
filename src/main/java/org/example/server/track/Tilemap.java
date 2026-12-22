package org.example.server.track;

import java.util.Objects;

/**
 * Tilemap di gara. Celle: {@code int[row][col]}, con {@code row} = asse Y, {@code col} = asse X.
 * Ogni valore deve essere registrato nel {@link TileRegistry}; la validazione avviene alla costruzione.
 */
public final class Tilemap {

    private final int[][] cells;
    private final TileType[][] types;
    private final int tileSize;
    private final TileRegistry registry;

    public Tilemap(int[][] source, int tileSize, TileRegistry registry) {
        Objects.requireNonNull(source, "source");
        this.registry = Objects.requireNonNull(registry, "registry");
        if (tileSize <= 0) throw new IllegalArgumentException("tileSize deve essere > 0");
        if (source.length == 0 || source[0] == null || source[0].length == 0) {
            throw new IllegalArgumentException("tilemap vuota");
        }

        int cols = source[0].length;
        this.tileSize = tileSize;
        this.cells = new int[source.length][];
        this.types = new TileType[source.length][cols];
        for (int r = 0; r < source.length; r++) {
            if (source[r] == null || source[r].length != cols) {
                throw new IllegalArgumentException("tilemap non rettangolare alla riga " + r);
            }
            cells[r] = source[r].clone();
            for (int c = 0; c < cols; c++) {
                if (!registry.contains(cells[r][c])) {
                    throw new IllegalArgumentException("tile id sconosciuto " + cells[r][c] + " in (" + c + "," + r + ")");
                }
                types[r][c] = registry.get(cells[r][c]);
            }
        }
    }

    public int getRows() { return cells.length; }
    public int getCols() { return cells[0].length; }
    public int getTileSize() { return tileSize; }
    public double getWidth() { return (double) getCols() * tileSize; }
    public double getHeight() { return (double) getRows() * tileSize; }
    public TileRegistry getRegistry() { return registry; }

    /** Tipo di tile alle coordinate di cella; fuori mappa ritorna {@link TileRegistry#OUT_OF_BOUNDS}. */
    public TileType typeAtCell(int col, int row) {
        if (row < 0 || row >= cells.length || col < 0 || col >= cells[0].length) {
            return registry.outOfBounds();
        }
        return types[row][col];
    }

    /** Tipo di tile alle coordinate del mondo (pixel). */
    public TileType typeAt(double worldX, double worldY) {
        return typeAtCell((int) Math.floor(worldX / tileSize), (int) Math.floor(worldY / tileSize));
    }
}
