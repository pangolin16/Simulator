package game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import game.AnteaterGame;
import game.Constants;

public class HighScoresScreen extends AbstractScreen {

    private final ShapeRenderer sr   = new ShapeRenderer();
    private final BitmapFont    font;
    private final int[]         scores;

    public HighScoresScreen(AnteaterGame game) {
        super(game);
        this.font   = game.assets.font;
        this.scores = game.getHighScores();
    }

    @Override
    public void render(float delta) {
        updateFade(delta);

        Gdx.gl.glClearColor(0.04f, 0.10f, 0.03f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.viewport.apply();
        sr.setProjectionMatrix(game.viewport.getCamera().combined);
        sr.begin(ShapeType.Filled);
        sr.setColor(0.04f, 0.10f, 0.03f, 1f);
        sr.rect(0, 0, Constants.VIRTUAL_WIDTH, Constants.VIRTUAL_HEIGHT);
        sr.end();

        batch.setProjectionMatrix(game.viewport.getCamera().combined);
        batch.begin();

        font.getData().setScale(0.7f);
        font.setColor(new Color(0.5f, 0.9f, 0.3f, 1f));
        drawCentred("HIGH SCORES", 162f);

        font.getData().setScale(0.45f);
        for (int i = 0; i < Math.min(scores.length, Constants.HIGH_SCORES_COUNT); i++) {
            Color c = i == 0 ? Color.GOLD : (i == 1 ? Color.LIGHT_GRAY : (i == 2 ? new Color(0.8f,0.5f,0.2f,1f) : Color.WHITE));
            font.setColor(c);
            String line = String.format("%2d.  %6d", i + 1, scores[i]);
            drawCentred(line, 145f - i * 13f);
        }

        if (scores.length == 0 || scores[0] == 0) {
            font.getData().setScale(0.4f);
            font.setColor(Color.GRAY);
            drawCentred("No scores yet — start a run!", 80f);
        }

        font.getData().setScale(0.38f);
        font.setColor(Color.GRAY);
        drawCentred("ESC to return", 10f);

        batch.end();
        drawFade();

        if (Gdx.input.isKeyJustPressed(Keys.ESCAPE) || Gdx.input.isKeyJustPressed(Keys.ENTER)) {
            game.setScreen(new MainMenuScreen(game));
        }
    }

    private void drawCentred(String text, float y) {
        GlyphLayout gl = new GlyphLayout(font, text);
        font.draw(batch, text, (Constants.VIRTUAL_WIDTH - gl.width) / 2f, y);
    }

    @Override public void resize(int w, int h) { game.viewport.update(w, h, true); }

    @Override
    public void dispose() {
        super.dispose();
        sr.dispose();
    }
}
