package game.entities;

import game.Constants;

public enum InsectType {
    ANT     (Constants.ANT_HUNGER,     6f,  0.6f, 0xFF000000),   // RGBA black
    TERMITE (Constants.TERMITE_HUNGER, 10f, 0.3f, 0xC8A05AFF),   // tan
    BEETLE  (Constants.BEETLE_HUNGER,  12f, 0.1f, 0x2255AAFF);   // blue

    public final float hungerValue;
    public final float size;
    /** Spawn weight — higher = more common */
    public final float spawnWeight;
    public final int   rgba;

    InsectType(float hungerValue, float size, float spawnWeight, int rgba) {
        this.hungerValue  = hungerValue;
        this.size         = size;
        this.spawnWeight  = spawnWeight;
        this.rgba         = rgba;
    }
}
