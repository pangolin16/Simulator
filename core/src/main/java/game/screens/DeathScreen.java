package game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import game.AnteaterGame;
import game.Constants;
import game.RunStats;

public class DeathScreen extends AbstractScreen {

    private final RunStats stats;
    private final ShapeRenderer sr = new ShapeRenderer();
    private final BitmapFont font;
    private boolean enterPressed = false;
    private float showDelay = 1.2f;   // brief pause before accepting input

    public DeathScreen(AnteaterGame game, RunStats stats) {
        super(game);
        this.stats = stats;
        this.font  = game.assets.font;
        game.saveScore(stats.score);
    }

    @Override
    public void render(float delta) {
        updateFade(delta);
        showDelay -= delta;

        Gdx.gl.glClearColor(0.08f, 0.02f, 0.02f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.viewport.apply();
        sr.setProjectionMatrix(game.viewport.getCamera().combined);
        sr.begin(ShapeType.Filled);
        sr.setColor(0.12f, 0.02f, 0.02f, 1f);
        sr.rect(0, 0, Constants.VIRTUAL_WIDTH, Constants.VIRTUAL_HEIGHT);
        sr.end();

        batch.setProjectionMatrix(game.viewport.getCamera().combined);
        batch.begin();

        font.getData().setScale(1.1f);
        font.setColor(Color.SCARLET);
        drawCentred("YOU DIED", 150f);

        font.getData().setScale(0.45f);
        font.setColor(Color.LIGHT_GRAY);
        drawCentred("Cause: " + stats.causeOfDeath.toUpperCase(), 128f);

        font.getData().setScale(0.5f);
        font.setColor(Color.WHITE);
        int mins = (int)(stats.survivalTime / 60);
        int secs = (int)(stats.survivalTime % 60);
        drawCentred(String.format("SURVIVED  %02d:%02d", mins, secs), 108f);
        drawCentred("INSECTS EATEN   " + stats.insectsEaten,          92f);
        drawCentred("COLONIES RAIDED " + stats.coloniesRaided,        76f);

        font.getData().setScale(0.7f);
        font.setColor(Color.YELLOW);
        drawCentred("SCORE  " + stats.score, 56f);

        if (showDelay <= 0) {
            font.getData().setScale(0.4f);
            font.setColor(new Color(0.8f, 0.8f, 0.8f, (float)(0.5 + 0.5 * Math.sin(showDelay * -8f))));
            drawCentred("PRESS ENTER TO PLAY AGAIN", 18f);
            drawCentred("ESC FOR MENU", 10f);
        }

        batch.end();
        drawFade();

        if (showDelay <= 0) {
            if (Gdx.input.isKeyJustPressed(Keys.ENTER) || Gdx.input.isKeyJustPressed(Keys.SPACE)) {
                game.startNewRun();
            }
            if (Gdx.input.isKeyJustPressed(Keys.ESCAPE)) {
                game.setScreen(new MainMenuScreen(game));
            }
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
