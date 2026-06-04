package game.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Fixed-cell spatial hash grid for fast range queries.
 * All coordinates are in world-pixel units.
 */
public class SpatialGrid<T> {

    private final float cellSize;
    private final Map<Long, List<T>> cells = new HashMap<>();

    public SpatialGrid(float cellSize) {
        this.cellSize = cellSize;
    }

    public void clear() {
        cells.clear();
    }

    public void insert(float x, float y, T obj) {
        long key = key(x, y);
        cells.computeIfAbsent(key, k -> new ArrayList<>()).add(obj);
    }

    public void query(float cx, float cy, float radius, List<T> out) {
        int minGX = cellX(cx - radius);
        int maxGX = cellX(cx + radius);
        int minGY = cellY(cy - radius);
        int maxGY = cellY(cy + radius);
        float r2 = radius * radius;
        for (int gx = minGX; gx <= maxGX; gx++) {
            for (int gy = minGY; gy <= maxGY; gy++) {
                List<T> cell = cells.get(pack(gx, gy));
                if (cell == null) continue;
                for (T obj : cell) out.add(obj);
            }
        }
    }

    private long key(float x, float y)         { return pack(cellX(x), cellY(y)); }
    private int  cellX(float x)                { return (int)Math.floor(x / cellSize); }
    private int  cellY(float y)                { return (int)Math.floor(y / cellSize); }
    private long pack(int gx, int gy)          { return ((long)gx & 0xFFFFFFFFL) | (((long)gy & 0xFFFFFFFFL) << 32); }
}
