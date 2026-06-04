package game.utils;

/**
 * 2D Simplex noise — Stefan Gustavson's algorithm, Java port.
 * Accepts a per-instance seed offset so each WorldGenerator gets independent noise.
 */
public final class SimplexNoise {

    private static final int[] PERM_SRC = {
        151,160,137, 91, 90, 15,131, 13,201, 95, 96, 53,194,233,  7,225,
        140, 36,103, 30, 69,142,  8, 99, 37,240, 21, 10, 23,190,  6,148,
        247,120,234, 75,  0, 26,197, 62, 94,252,219,203,117, 35, 11, 32,
         57,177, 33, 88,237,149, 56, 87,174, 20,125,136,171,168, 68,175,
         74,165, 71,134,139, 48, 27,166, 77,146,158,231, 83,111,229,122,
         60,211,133,230,220,105, 92, 41, 55, 46,245, 40,244,102,143, 54,
         65, 25, 63,161,  1,216, 80, 73,209, 76,132,187,208, 89, 18,169,
        200,196,135,130,116,188,159, 86,164,100,109,198,173,186,  3, 64,
         52,217,226,250,124,123,  5,202, 38,147,118,126,255, 82, 85,212,
        207,206, 59,227, 47, 16, 58, 17,182,189, 28, 42,223,183,170,213,
        119,248,152,  2, 44,154,163, 70,221,153,101,155,167, 43,172,  9,
        129, 22, 39,253, 19, 98,108,110, 79,113,224,232,178,185,112,104,
        218,246, 97,228,251, 34,242,193,238,210,144, 12,191,179,162,241,
         81, 51,145,235,249, 14,239,107, 49,192,214, 31,181,199,106,157,
        184, 84,204,176,115,121, 50, 45,127,  4,150,254,138,236,205, 93,
        222,114, 67, 29, 24, 72,243,141,128,195, 78, 66,215, 61,156,180
    };

    private static final int[][] GRAD3 = {
        {1,1},{-1,1},{1,-1},{-1,-1},{1,0},{-1,0},{0,1},{0,-1},
        {1,1},{-1,1},{1,-1},{-1,-1}
    };

    private static final float F2 = 0.5f * ((float)Math.sqrt(3.0) - 1.0f);
    private static final float G2 = (3.0f - (float)Math.sqrt(3.0)) / 6.0f;

    private final int[] perm = new int[512];

    public SimplexNoise(long seed) {
        int[] p = PERM_SRC.clone();
        // Fisher-Yates shuffle with seed
        java.util.Random rng = new java.util.Random(seed);
        for (int i = 255; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            int tmp = p[i]; p[i] = p[j]; p[j] = tmp;
        }
        for (int i = 0; i < 512; i++) perm[i] = p[i & 255];
    }

    public float noise(float xin, float yin) {
        float s  = (xin + yin) * F2;
        int   i  = floor(xin + s);
        int   j  = floor(yin + s);
        float t  = (i + j) * G2;
        float x0 = xin - (i - t);
        float y0 = yin - (j - t);

        int i1, j1;
        if (x0 > y0) { i1 = 1; j1 = 0; }
        else          { i1 = 0; j1 = 1; }

        float x1 = x0 - i1 + G2;
        float y1 = y0 - j1 + G2;
        float x2 = x0 - 1.0f + 2.0f * G2;
        float y2 = y0 - 1.0f + 2.0f * G2;

        int ii = i & 255, jj = j & 255;
        int gi0 = perm[ii      + perm[jj     ]] % 12;
        int gi1 = perm[ii + i1 + perm[jj + j1]] % 12;
        int gi2 = perm[ii +  1 + perm[jj +  1]] % 12;

        float n0 = contrib(gi0, x0, y0);
        float n1 = contrib(gi1, x1, y1);
        float n2 = contrib(gi2, x2, y2);
        return 70.0f * (n0 + n1 + n2);
    }

    /** octave noise, normalised to [-1, 1] */
    public float octave(float x, float y, int octaves, float persistence, float lacunarity) {
        float val = 0, amp = 1, freq = 1, max = 0;
        for (int i = 0; i < octaves; i++) {
            val  += noise(x * freq, y * freq) * amp;
            max  += amp;
            amp  *= persistence;
            freq *= lacunarity;
        }
        return val / max;
    }

    private float contrib(int gi, float x, float y) {
        float t = 0.5f - x * x - y * y;
        if (t < 0) return 0;
        t *= t;
        return t * t * dot(GRAD3[gi], x, y);
    }

    private static float dot(int[] g, float x, float y) {
        return g[0] * x + g[1] * y;
    }

    private static int floor(float x) {
        return x > 0 ? (int)x : (int)x - 1;
    }
}
