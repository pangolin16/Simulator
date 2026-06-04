package game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.MathUtils;
import game.Constants;
import game.entities.Player;
import game.world.Season;
import game.world.WeatherState;

public class HUD {

    private static final float BAR_W     = 64f;
    private static final float BAR_H     = 6f;
    private static final float BAR_PAD   = 2f;
    private static final float HUD_X     = 4f;
    private static final float HUD_Y     = 170f;

    private final ShapeRenderer sr;
    private final BitmapFont    font;

    public HUD() {
        sr   = new ShapeRenderer();
        font = new BitmapFont();
        font.getData().setScale(0.4f);
    }

    public void render(SpriteBatch batch, Player player, float dayTime,
                       WeatherState weather, Season season, int score) {
        batch.end();

        // ---- bars (shape renderer) ----
        sr.setProjectionMatrix(batch.getProjectionMatrix());
        sr.begin(ShapeType.Filled);

        float hungerPct = MathUtils.clamp(player.getHunger() / Constants.HUNGER_MAX, 0, 1);
        float healthPct = MathUtils.clamp(player.getHealth() / Constants.HEALTH_MAX, 0, 1);

        drawBar(sr, HUD_X, HUD_Y,      BAR_W, BAR_H, hungerPct, Color.ORANGE,   Color.DARK_GRAY, "HUNGER");
        drawBar(sr, HUD_X, HUD_Y - 10, BAR_W, BAR_H, healthPct, Color.SCARLET, Color.DARK_GRAY,  "HEALTH");

        // Time-of-day indicator
        drawTimeIcon(sr, 84, HUD_Y - 3, dayTime);

        sr.end();

        // ---- text labels ----
        batch.begin();
        font.setColor(Color.WHITE);
        font.draw(batch, "SCORE " + score,           HUD_X, HUD_Y - 22);
        font.draw(batch, weather.name(),             84, HUD_Y - 14);
        font.draw(batch, season.name() + " SEASON",  84, HUD_Y - 22);
    }

    private void drawBar(ShapeRenderer sr, float x, float y, float w, float h,
                         float pct, Color fill, Color bg, String label) {
        sr.setColor(bg);
        sr.rect(x, y, w, h);
        sr.setColor(fill);
        sr.rect(x, y, w * pct, h);
        // Border
        sr.setColor(Color.LIGHT_GRAY);
        // (outline via 4 lines for pixelated look)
        sr.rectLine(x, y, x + w, y, 1);
        sr.rectLine(x, y + h, x + w, y + h, 1);
        sr.rectLine(x, y, x, y + h, 1);
        sr.rectLine(x + w, y, x + w, y + h, 1);
    }

    private void drawTimeIcon(ShapeRenderer sr, float x, float y, float dayTime) {
        float t = (dayTime % Constants.DAY_CYCLE_DURATION) / Constants.DAY_CYCLE_DURATION;
        boolean isNight = (dayTime % Constants.DAY_CYCLE_DURATION) >= Constants.NIGHT_START;
        sr.setColor(isNight ? Color.NAVY : Color.YELLOW);
        sr.circle(x, y, 5);
    }

    public void resize(int w, int h) {
        // ShapeRenderer projection is driven by the SpriteBatch projection matrix
    }

    public void dispose() {
        sr.dispose();
        font.dispose();
    }
}
