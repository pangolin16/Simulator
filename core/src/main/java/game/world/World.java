package game.world;

import game.Constants;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class World {

    private static final int LOAD_RADIUS_CHUNKS = 3;  // chunks around camera

    private final WorldGenerator generator;
    private final Map<Long, Chunk> chunks = new HashMap<>();

    /** Chunks loaded this frame (cleared each frame by GameScreen before chunk update). */
    public final java.util.List<Chunk> newlyLoadedChunks = new java.util.ArrayList<>();

    public World(long seed) {
        this.generator = new WorldGenerator(seed);
    }

    // ---- Chunk management ----

    public void updateLoadedChunks(float camX, float camY) {
        int camCX = worldToChunk(camX);
        int camCY = worldToChunk(camY);

        // Load needed chunks
        for (int dy = -LOAD_RADIUS_CHUNKS; dy <= LOAD_RADIUS_CHUNKS; dy++) {
            for (int dx = -LOAD_RADIUS_CHUNKS; dx <= LOAD_RADIUS_CHUNKS; dx++) {
                long key = pack(camCX + dx, camCY + dy);
                if (!chunks.containsKey(key)) {
                    Chunk c = generator.generate(camCX + dx, camCY + dy);
                    chunks.put(key, c);
                    newlyLoadedChunks.add(c);
                }
            }
        }

        // Unload distant chunks (keep memory bounded)
        chunks.entrySet().removeIf(e -> {
            int cx = (int)(e.getKey() & 0xFFFFFFFFL);
            int cy = (int)(e.getKey() >>> 32);
            return Math.abs(cx - camCX) > LOAD_RADIUS_CHUNKS + 2
                || Math.abs(cy - camCY) > LOAD_RADIUS_CHUNKS + 2;
        });
    }

    // ---- Tile queries ----

    public TileType getTileAt(float wx, float wy) {
        int tx = worldToTile(wx);
        int ty = worldToTile(wy);
        return getTileAtTile(tx, ty);
    }

    public TileType getTileAtTile(int tx, int ty) {
        int cx = Math.floorDiv(tx, Chunk.SIZE);
        int cy = Math.floorDiv(ty, Chunk.SIZE);
        Chunk chunk = chunks.get(pack(cx, cy));
        if (chunk == null) return TileType.JUNGLE_FLOOR;
        int lx = Math.floorMod(tx, Chunk.SIZE);
        int ly = Math.floorMod(ty, Chunk.SIZE);
        return chunk.getTile(lx, ly);
    }

    public boolean isPassable(float wx, float wy) {
        return getTileAt(wx, wy).passable;
    }

    public float getSpeedMultiplier(float wx, float wy) {
        return getTileAt(wx, wy).speedMult;
    }

    public Collection<Chunk> getLoadedChunks() { return chunks.values(); }

    // ---- LOS raycast ----

    public boolean hasLineOfSight(float x1, float y1, float x2, float y2) {
        float dx = x2 - x1, dy = y2 - y1;
        float len = (float)Math.sqrt(dx * dx + dy * dy);
        int steps = (int)(len / (Constants.TILE_SIZE * 0.5f)) + 1;
        float sx = dx / steps, sy = dy / steps;
        float cx = x1, cy = y1;
        for (int i = 0; i < steps; i++) {
            if (!isPassable(cx, cy)) return false;
            cx += sx; cy += sy;
        }
        return true;
    }

    // ---- Helpers ----

    public static int worldToTile(float w)   { return (int)Math.floor(w / Constants.TILE_SIZE); }
    public static int worldToChunk(float w)  { return Math.floorDiv(worldToTile((int)w), Chunk.SIZE); }
    public static float chunkToWorld(int c)  { return c * Chunk.SIZE * Constants.TILE_SIZE; }

    private static long pack(int cx, int cy) {
        return ((long)cx & 0xFFFFFFFFL) | (((long)cy & 0xFFFFFFFFL) << 32);
    }
}
