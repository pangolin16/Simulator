package game.world;

import game.Constants;
import game.utils.SimplexNoise;
import java.util.Random;

public class WorldGenerator {

    private static final float BASE_SCALE     = 0.04f;
    private static final float DETAIL_SCALE   = 0.09f;
    private static final float RIVER_SCALE    = 0.015f;
    private static final float BUSH_THRESHOLD = 0.55f;
    private static final float WATER_THRESHOLD = 0.58f;
    private static final float MUD_THRESHOLD   = 0.35f;
    private static final float CANOPY_THRESHOLD = 0.25f;

    private final SimplexNoise terrain;
    private final SimplexNoise detail;
    private final SimplexNoise river;
    private final long seed;

    public WorldGenerator(long seed) {
        this.seed   = seed;
        terrain = new SimplexNoise(seed);
        detail  = new SimplexNoise(seed ^ 0xDEADBEEFL);
        river   = new SimplexNoise(seed ^ 0xCAFEBABEL);
    }

    public Chunk generate(int cx, int cy) {
        Chunk chunk = new Chunk();
        Random rng  = new Random(seed ^ ((long)cx * 0x9E3779B9L) ^ ((long)cy * 0x6C62272EL));

        int baseX = cx * Chunk.SIZE;
        int baseY = cy * Chunk.SIZE;

        for (int ty = 0; ty < Chunk.SIZE; ty++) {
            for (int tx = 0; tx < Chunk.SIZE; tx++) {
                int   wx = baseX + tx;
                int   wy = baseY + ty;

                float n  = terrain.octave(wx * BASE_SCALE,   wy * BASE_SCALE,   3, 0.5f, 2f);
                float d  = detail .octave(wx * DETAIL_SCALE, wy * DETAIL_SCALE, 2, 0.5f, 2f) * 0.4f;
                float rv = Math.abs(river.noise(wx * RIVER_SCALE, wy * RIVER_SCALE));

                float combined = n + d;

                TileType tile;
                if (rv < 0.08f) {
                    tile = TileType.WATER;
                } else if (combined > BUSH_THRESHOLD) {
                    tile = TileType.DENSE_BUSH;
                } else if (combined > CANOPY_THRESHOLD) {
                    tile = TileType.CANOPY;
                } else if (combined < -WATER_THRESHOLD) {
                    tile = TileType.WATER;
                } else if (combined < -MUD_THRESHOLD) {
                    tile = TileType.MUD;
                } else {
                    tile = TileType.JUNGLE_FLOOR;
                }

                // Scatter logs and rocks in passable areas
                if (tile == TileType.JUNGLE_FLOOR && rng.nextFloat() < 0.018f) {
                    tile = rng.nextBoolean() ? TileType.LOG : TileType.ROCK;
                }

                chunk.setTile(tx, ty, tile);
            }
        }

        // Clear a guaranteed safe spawn patch around world origin
        if (cx == 0 && cy == 0) {
            for (int ty = 4; ty < 12; ty++)
                for (int tx = 4; tx < 12; tx++)
                    chunk.setTile(tx, ty, TileType.JUNGLE_FLOOR);
        }

        // POI placement — ant mound
        if (rng.nextFloat() < 0.25f) {
            int px = 2 + rng.nextInt(Chunk.SIZE - 4);
            int py = 2 + rng.nextInt(Chunk.SIZE - 4);
            if (chunk.getTile(px, py).passable) {
                float wx = (baseX + px) * Constants.TILE_SIZE + Constants.TILE_SIZE / 2f;
                float wy = (baseY + py) * Constants.TILE_SIZE + Constants.TILE_SIZE / 2f;
                chunk.pois.add(new Chunk.POI(Chunk.POIType.ANT_MOUND, wx, wy));
                // Clear a 2x2 patch so it's accessible
                for (int dy2 = -1; dy2 <= 1; dy2++)
                    for (int dx2 = -1; dx2 <= 1; dx2++)
                        chunk.setTile(px + dx2, py + dy2, TileType.JUNGLE_FLOOR);
            }
        }

        // Termite hill
        if (rng.nextFloat() < 0.15f) {
            int px = 2 + rng.nextInt(Chunk.SIZE - 4);
            int py = 2 + rng.nextInt(Chunk.SIZE - 4);
            if (chunk.getTile(px, py).passable) {
                float wx = (baseX + px) * Constants.TILE_SIZE + Constants.TILE_SIZE / 2f;
                float wy = (baseY + py) * Constants.TILE_SIZE + Constants.TILE_SIZE / 2f;
                chunk.pois.add(new Chunk.POI(Chunk.POIType.TERMITE_HILL, wx, wy));
                for (int dy2 = -1; dy2 <= 1; dy2++)
                    for (int dx2 = -1; dx2 <= 1; dx2++)
                        chunk.setTile(px + dx2, py + dy2, TileType.JUNGLE_FLOOR);
            }
        }

        // Predator spawns (don't spawn right next to origin)
        if (Math.abs(cx) + Math.abs(cy) > 2) {
            if (rng.nextFloat() < 0.12f) {
                float wx = (baseX + rng.nextInt(Chunk.SIZE)) * Constants.TILE_SIZE;
                float wy = (baseY + rng.nextInt(Chunk.SIZE)) * Constants.TILE_SIZE;
                chunk.pois.add(new Chunk.POI(Chunk.POIType.JAGUAR_SPAWN, wx, wy));
            }
            if (rng.nextFloat() < 0.08f) {
                float wx = (baseX + rng.nextInt(Chunk.SIZE)) * Constants.TILE_SIZE;
                float wy = (baseY + rng.nextInt(Chunk.SIZE)) * Constants.TILE_SIZE;
                chunk.pois.add(new Chunk.POI(Chunk.POIType.EAGLE_SPAWN, wx, wy));
            }
        }

        return chunk;
    }
}
