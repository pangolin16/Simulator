package game;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.utils.Disposable;
import game.world.TileType;

import java.util.EnumMap;
import java.util.Map;

/**
 * All textures are generated at runtime via Pixmap so no image files are
 * required.  Replace with a TextureAtlas once real artwork is available.
 */
public class GameAssets implements Disposable {

    private final java.util.List<Texture> managed = new java.util.ArrayList<>();

    // Tile textures (16×16)
    public final Map<TileType, Texture> tiles = new EnumMap<>(TileType.class);

    // Entity textures
    public Texture player;
    public Texture playerHurt;
    public Texture ant, termite, beetle;
    public Texture antMound, termiteHill;
    public Texture jaguar, eagle, poacher;
    public Texture shadow;        // eagle dive shadow
    public Texture net;           // poacher net

    // UI
    public BitmapFont font;

    public void create() {
        for (TileType t : TileType.values()) {
            tiles.put(t, tile(t.rgba));
        }

        player      = playerTex(false);
        playerHurt  = playerTex(true);
        ant         = circTex(6,  0x111111FF);
        termite     = circTex(8,  0xC8A05AFF);
        beetle      = circTex(10, 0x2255AAFF);
        antMound    = moundTex(0x7B5E3AFF, false);
        termiteHill = moundTex(0xB09040FF, true);
        jaguar      = jaguarTex();
        eagle       = eagleTex();
        poacher     = poacherTex();
        shadow      = shadowTex();
        net         = netTex();

        font = new BitmapFont();
        font.getData().setScale(0.5f);
    }

    // ---- Tile ----

    private Texture tile(int rgba) {
        Pixmap pm = new Pixmap(16, 16, Format.RGBA8888);
        pm.setColor(rgba(rgba));
        pm.fill();
        // Subtle edge darkening for grid definition
        pm.setColor(darken(rgba(rgba), 0.85f));
        pm.drawRectangle(0, 0, 16, 16);
        return reg(pm);
    }

    // ---- Player (anteater) ----

    private Texture playerTex(boolean hurt) {
        Pixmap pm = new Pixmap(16, 16, Format.RGBA8888);
        // Body — grey-brown
        pm.setColor(hurt ? new Color(1f, 0.4f, 0.4f, 1f) : new Color(0.55f, 0.48f, 0.38f, 1f));
        pm.fillRectangle(2, 3, 10, 9);
        // Snout
        pm.setColor(hurt ? new Color(1f, 0.3f, 0.3f, 1f) : new Color(0.40f, 0.35f, 0.28f, 1f));
        pm.fillRectangle(12, 6, 4, 3);
        // Eyes
        pm.setColor(Color.BLACK);
        pm.drawPixel(4, 10);
        pm.drawPixel(4, 11);
        // Tail
        pm.setColor(new Color(0.35f, 0.30f, 0.22f, 1f));
        pm.fillRectangle(0, 4, 3, 5);
        return reg(pm);
    }

    // ---- Insects ----

    private Texture circTex(int diameter, int rgba) {
        Pixmap pm = new Pixmap(diameter, diameter, Format.RGBA8888);
        pm.setColor(rgba(rgba));
        pm.fillCircle(diameter / 2, diameter / 2, diameter / 2 - 1);
        pm.setColor(Color.BLACK);
        pm.drawCircle(diameter / 2, diameter / 2, diameter / 2 - 1);
        return reg(pm);
    }

    // ---- Colonies ----

    private Texture moundTex(int baseRgba, boolean lines) {
        Pixmap pm = new Pixmap(24, 24, Format.RGBA8888);
        pm.setColor(rgba(baseRgba));
        pm.fillCircle(12, 12, 11);
        pm.setColor(darken(rgba(baseRgba), 0.7f));
        pm.drawCircle(12, 12, 11);
        if (lines) {
            // Termite hill has horizontal tunnel lines
            pm.setColor(darken(rgba(baseRgba), 0.75f));
            for (int y = 6; y < 18; y += 3) pm.drawLine(4, y, 20, y);
        } else {
            // Ant mound tunnel entrance
            pm.setColor(Color.BLACK);
            pm.fillCircle(12, 12, 3);
        }
        return reg(pm);
    }

    // ---- Predators ----

    private Texture jaguarTex() {
        Pixmap pm = new Pixmap(14, 14, Format.RGBA8888);
        pm.setColor(new Color(0.9f, 0.6f, 0.1f, 1f));
        pm.fillRectangle(1, 1, 12, 12);
        pm.setColor(Color.BLACK);
        pm.drawRectangle(1, 1, 12, 12);
        // Spots
        pm.fillRectangle(3, 3, 2, 2);
        pm.fillRectangle(9, 3, 2, 2);
        pm.fillRectangle(5, 8, 2, 2);
        pm.fillRectangle(2, 8, 2, 2);
        pm.fillRectangle(10, 8, 2, 2);
        return reg(pm);
    }

    private Texture eagleTex() {
        Pixmap pm = new Pixmap(14, 10, Format.RGBA8888);
        pm.setColor(new Color(0.45f, 0.35f, 0.2f, 1f));
        pm.fillTriangle(7, 0, 0, 10, 14, 10);
        pm.setColor(new Color(0.9f, 0.85f, 0.7f, 1f));
        pm.fillRectangle(5, 5, 4, 4);
        pm.setColor(Color.BLACK);
        pm.drawPixel(6, 7); pm.drawPixel(8, 7);
        return reg(pm);
    }

    private Texture poacherTex() {
        Pixmap pm = new Pixmap(10, 14, Format.RGBA8888);
        pm.setColor(new Color(0.6f, 0.55f, 0.35f, 1f));
        pm.fillRectangle(2, 4, 6, 8);  // body
        pm.setColor(new Color(0.85f, 0.75f, 0.6f, 1f));
        pm.fillCircle(5, 3, 3);        // head
        pm.setColor(Color.BLACK);
        pm.drawPixel(4, 3); pm.drawPixel(6, 3);
        return reg(pm);
    }

    private Texture shadowTex() {
        Pixmap pm = new Pixmap(20, 14, Format.RGBA8888);
        pm.setColor(new Color(0f, 0f, 0f, 0.45f));
        pm.fillCircle(10, 7, 8);
        return reg(pm);
    }

    private Texture netTex() {
        Pixmap pm = new Pixmap(16, 16, Format.RGBA8888);
        pm.setColor(new Color(0.9f, 0.85f, 0.6f, 0.8f));
        for (int i = 0; i < 16; i += 3) {
            pm.drawLine(i, 0, 0, i);
            pm.drawLine(i, 15, 15, i);
        }
        return reg(pm);
    }

    // ---- Helpers ----

    private Texture reg(Pixmap pm) {
        Texture t = new Texture(pm);
        t.setFilter(TextureFilter.Nearest, TextureFilter.Nearest);
        pm.dispose();
        managed.add(t);
        return t;
    }

    private static Color rgba(int packed) {
        return new Color(packed);
    }

    private static Color darken(Color c, float factor) {
        return new Color(c.r * factor, c.g * factor, c.b * factor, c.a);
    }

    @Override
    public void dispose() {
        for (Texture t : managed) t.dispose();
        managed.clear();
        if (font != null) font.dispose();
    }
}
