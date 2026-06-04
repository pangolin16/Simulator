package game.world;

public enum TileType {
    JUNGLE_FLOOR  (true,  1.0f, 0x37642800),  // passable, full speed, dark green
    MUD           (true,  0.65f,0x64503200),  // passable, slow
    CANOPY        (true,  0.9f, 0x1E4A1400),  // passable, slightly slower, blocks eagles
    DENSE_BUSH    (false, 0f,   0x163C0A00),  // impassable
    WATER         (false, 0f,   0x284E7800),  // impassable
    LOG           (false, 0f,   0x78572C00),  // impassable
    ROCK          (false, 0f,   0x4B4B4B00);  // impassable

    public final boolean passable;
    public final float   speedMult;
    /** RGBA8888 packed color for Pixmap fill */
    public final int     rgba;

    TileType(boolean passable, float speedMult, int rgba) {
        this.passable  = passable;
        this.speedMult = speedMult;
        this.rgba      = rgba | 0xFF;       // ensure full alpha
    }
}
