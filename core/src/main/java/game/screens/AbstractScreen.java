package game.screens;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import game.AnteaterGame;
import game.Constants;

public abstract class AbstractScreen implements Screen {

    protected final AnteaterGame game;
    protected final SpriteBatch  batch;

    // Simple fade transition
    private float fadeAlpha    = 1f;
    private boolean fadingIn   = true;
    private static final float FADE_SPEED = 2f;

    private final ShapeRenderer fadeSr = new ShapeRenderer();

    protected AbstractScreen(AnteaterGame game) {
        this.game  = game;
        this.batch = game.batch;
    }

    @Override public void show()   { fadeAlpha = 1f; fadingIn = true; }
    @Override public void hide()   {}
    @Override public void pause()  {}
    @Override public void resume() {}

    protected void updateFade(float delta) {
        if (fadingIn && fadeAlpha > 0) {
            fadeAlpha = Math.max(0, fadeAlpha - FADE_SPEED * delta);
        }
    }

    protected void drawFade() {
        if (fadeAlpha <= 0) return;
        fadeSr.setProjectionMatrix(batch.getProjectionMatrix());
        fadeSr.begin(ShapeType.Filled);
        fadeSr.setColor(0f, 0f, 0f, fadeAlpha);
        fadeSr.rect(0, 0, Constants.VIRTUAL_WIDTH, Constants.VIRTUAL_HEIGHT);
        fadeSr.end();
    }

    @Override
    public void dispose() {
        fadeSr.dispose();
    }
}
