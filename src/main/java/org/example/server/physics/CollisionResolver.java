package org.example.server.physics;

import org.example.server.track.TileType;
import org.example.server.track.Tilemap;

/**
 * Collisione auto (cerchio) contro i tile solidi.
 * Per ogni tile solido nel raggio dell'auto: spinge fuori l'auto lungo la normale
 * e riflette la componente della velocità verso il muro, con restituzione {@code bounce}.
 * Fuori dalla mappa tutto è solido.
 */
public final class CollisionResolver {

    private static final int MAX_PASSES = 2;

    private CollisionResolver() {}

    /** @return true se c'è stato almeno un urto. */
    public static boolean resolve(Car car, Tilemap map) {
        double r = car.getStats().radius();
        double t = map.getTileSize();
        boolean anyHit = false;

        for (int pass = 0; pass < MAX_PASSES; pass++) {
            boolean passHit = false;
            int minCol = (int) Math.floor((car.getX() - r) / t);
            int maxCol = (int) Math.floor((car.getX() + r) / t);
            int minRow = (int) Math.floor((car.getY() - r) / t);
            int maxRow = (int) Math.floor((car.getY() + r) / t);

            for (int row = minRow; row <= maxRow; row++) {
                for (int col = minCol; col <= maxCol; col++) {
                    TileType type = map.typeAtCell(col, row);
                    if (type.solid() && pushOut(car, t, col, row, r, type.bounce())) {
                        passHit = true;
                    }
                }
            }
            anyHit |= passHit;
            if (!passHit) break;
        }
        return anyHit;
    }

    private static boolean pushOut(Car car, double tileSize, int col, int row, double radius, double bounce) {
        double minX = col * tileSize;
        double maxX = minX + tileSize;
        double minY = row * tileSize;
        double maxY = minY + tileSize;

        double x = car.getX();
        double y = car.getY();
        double closestX = clamp(x, minX, maxX);
        double closestY = clamp(y, minY, maxY);
        double dx = x - closestX;
        double dy = y - closestY;
        double dist2 = dx * dx + dy * dy;
        if (dist2 >= radius * radius) return false;

        double nx;
        double ny;
        double push;
        if (dist2 > 1e-12) {
            double dist = Math.sqrt(dist2);
            nx = dx / dist;
            ny = dy / dist;
            push = radius - dist;
        } else {
            // Centro dentro al tile: esce dal lato più vicino.
            double dLeft = x - minX;
            double dRight = maxX - x;
            double dTop = y - minY;
            double dBottom = maxY - y;
            double m = Math.min(Math.min(dLeft, dRight), Math.min(dTop, dBottom));
            if (m == dLeft) { nx = -1; ny = 0; }
            else if (m == dRight) { nx = 1; ny = 0; }
            else if (m == dTop) { nx = 0; ny = -1; }
            else { nx = 0; ny = 1; }
            push = m + radius;
        }

        car.setPosition(x + nx * push, y + ny * push);
        reflect(car, nx, ny, bounce);
        return true;
    }

    /** Rimbalzo: rimuove la componente di velocità entrante nel muro, con restituzione. */
    private static void reflect(Car car, double nx, double ny, double bounce) {
        double vx = car.getWorldVx();
        double vy = car.getWorldVy();
        double vn = vx * nx + vy * ny;
        if (vn < 0) {
            double k = (1 + bounce) * vn;
            car.setWorldVelocity(vx - k * nx, vy - k * ny);
        }
    }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
}
