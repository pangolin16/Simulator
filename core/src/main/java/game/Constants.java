package game;

public final class Constants {
    private Constants() {}

    // --- Display ---
    public static final int   VIRTUAL_WIDTH   = 320;
    public static final int   VIRTUAL_HEIGHT  = 180;
    public static final int   WINDOW_WIDTH    = 1280;
    public static final int   WINDOW_HEIGHT   = 720;

    // --- World ---
    public static final int   TILE_SIZE       = 16;
    public static final int   CHUNK_SIZE      = 16;
    public static final int   CHUNK_PIXEL_SIZE = CHUNK_SIZE * TILE_SIZE;

    // --- Player ---
    public static final float PLAYER_SIZE          = 14f;
    public static final float PLAYER_SPEED         = 60f;
    public static final float PLAYER_MUD_SPEED     = 36f;
    public static final float HUNGER_MAX           = 100f;
    public static final float HUNGER_DEPLETION     = 1.5f;   // per second
    public static final float HEALTH_MAX           = 100f;
    public static final float TONGUE_RANGE         = 30f;
    public static final float TONGUE_WIDTH         = 8f;
    public static final float TONGUE_DURATION      = 0.18f;
    public static final float TONGUE_COOLDOWN      = 0.5f;
    public static final float STUN_DURATION        = 3f;

    // --- Insects ---
    public static final float ANT_HUNGER            = 5f;
    public static final float TERMITE_HUNGER        = 12f;
    public static final float BEETLE_HUNGER         = 25f;
    public static final float INSECT_SPEED          = 22f;
    public static final float INSECT_FLEE_SPEED     = 40f;
    public static final float INSECT_FLEE_RANGE     = 28f;
    public static final float INSECT_RESPAWN_MIN    = 60f;
    public static final float INSECT_RESPAWN_MAX    = 120f;
    public static final int   MAX_INSECTS           = 50;

    // --- Colonies ---
    public static final float COLONY_RAID_DURATION  = 4f;
    public static final float COLONY_RESPAWN_TIME   = 300f;  // 5 min
    public static final float COLONY_SWARM_RADIUS   = 32f;

    // --- Predators ---
    public static final int   MAX_PREDATORS         = 5;
    public static final float JAGUAR_SPEED          = 55f;
    public static final float JAGUAR_CHASE_SPEED    = 100f;
    public static final float JAGUAR_SIGHT          = 160f;
    public static final float JAGUAR_ATTACK_RANGE   = 14f;
    public static final float JAGUAR_DAMAGE         = 20f;
    public static final float JAGUAR_ATTACK_COOLDOWN = 1.5f;
    public static final float EAGLE_SPEED           = 70f;
    public static final float EAGLE_SIGHT           = 240f;
    public static final float EAGLE_ATTACK_RANGE    = 16f;
    public static final float EAGLE_DIVE_TELEGRAPH  = 1.5f;
    public static final float EAGLE_DAMAGE          = 15f;
    public static final float EAGLE_ATTACK_COOLDOWN = 4f;
    public static final float POACHER_SPEED         = 40f;
    public static final float POACHER_DETECT_RANGE  = 96f;
    public static final float POACHER_NET_RANGE     = 48f;
    public static final float POACHER_NET_COOLDOWN  = 10f;
    public static final float POACHER_SPAWN_TIME    = 300f;  // 5 min
    public static final float PREDATOR_SCALE_INTERVAL = 300f;

    // --- Day / Night ---
    public static final float DAY_CYCLE_DURATION   = 600f;   // 10 min
    public static final float DAWN_START            = 0f;
    public static final float DAY_START             = 75f;
    public static final float DUSK_START            = 300f;
    public static final float NIGHT_START           = 375f;

    // --- Weather ---
    public static final float WEATHER_MIN_DURATION  = 120f;  // 2 min
    public static final float WEATHER_MAX_DURATION  = 480f;  // 8 min
    public static final float RAIN_SPEED_MULT       = 0.8f;
    public static final float MUD_SPEED_MULT        = 0.65f;

    // --- Season ---
    public static final float SEASON_DURATION       = 900f;  // 15 min

    // --- Score ---
    public static final int   SCORE_SURVIVAL_TICK   = 1;     // per second
    public static final int   SCORE_INSECT_BASE     = 5;
    public static final int   SCORE_COLONY_RAID     = 50;

    // --- High Scores ---
    public static final int   HIGH_SCORES_COUNT     = 10;
    public static final String PREF_HIGH_SCORES     = "highscores";
}
