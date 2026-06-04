package game.world;

import game.Constants;
import java.util.ArrayList;
import java.util.List;

public class Chunk {

    public static final int SIZE = Constants.CHUNK_SIZE;

    private final TileType[][] tiles = new TileType[SIZE][SIZE];
    /** Points of interest baked during generation — consumed once when chunk is loaded. */
    public final List<POI> pois = new ArrayList<>();

    public Chunk() {
        for (int y = 0; y < SIZE; y++)
            for (int x = 0; x < SIZE; x++)
                tiles[x][y] = TileType.JUNGLE_FLOOR;
    }

    public TileType getTile(int tx, int ty) {
        if (tx < 0 || tx >= SIZE || ty < 0 || ty >= SIZE) return TileType.JUNGLE_FLOOR;
        return tiles[tx][ty];
    }

    public void setTile(int tx, int ty, TileType type) {
        if (tx < 0 || tx >= SIZE || ty < 0 || ty >= SIZE) return;
        tiles[tx][ty] = type;
    }

    // ---- POI descriptor ----

    public enum POIType { ANT_MOUND, TERMITE_HILL, JAGUAR_SPAWN, EAGLE_SPAWN }

    public static class POI {
        public final POIType type;
        /** World-pixel coordinates of the POI centre */
        public final float wx, wy;
        public POI(POIType type, float wx, float wy) {
            this.type = type; this.wx = wx; this.wy = wy;
        }
    }
}
