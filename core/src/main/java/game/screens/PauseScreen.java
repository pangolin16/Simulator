package game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import game.AnteaterGame;
import game.Constants;

public class PauseScreen extends AbstractScreen {

    private final GameScreen gameScreen;
    private final ShapeRenderer sr = new ShapeRenderer();
    private final BitmapFont font;

    private static final String[] ITEMS = { "RESUME", "ABANDON RUN" };
    private int selected = 0;
    private float blinkTimer = 0f;

    public PauseScreen(AnteaterGame game, GameScreen gameScreen) {
        super(game);
        this.gameScreen = gameScreen;
        this.font = game.assets.font;
    }

    @Override
    public void show() { super.show(); selected = 0; blinkTimer = 0; }

    @Override
    public void render(float delta) {
        blinkTimer += delta;

        // Render the frozen game world behind the overlay
        gameScreen.renderFrozen();

        // Dark overlay
        sr.setProjectionMatrix(game.viewport.getCamera().combined);
        sr.begin(ShapeType.Filled);
        sr.setColor(0, 0, 0, 0.6f);
        sr.rect(0, 0, Constants.VIRTUAL_WIDTH, Constants.VIRTUAL_HEIGHT);
        // Panel
        sr.setColor(0.1f, 0.2f, 0.08f, 0.95f);
        sr.rect(80, 60, 160, 70);
        sr.end();

        batch.setProjectionMatrix(game.viewport.getCamera().combined);
        batch.begin();

        font.getData().setScale(0.7f);
        font.setColor(Color.WHITE);
        drawCentred("PAUSED", 122f);

        font.getData().setScale(0.5f);
        for (int i = 0; i < ITEMS.length; i++) {
            boolean blink = (i == selected) && (blinkTimer % 0.8f < 0.5f);
            font.setColor(blink ? Color.WHITE : (i == selected ? Color.YELLOW : Color.LIGHT_GRAY));
            drawCentred(ITEMS[i], 100f - i * 18f);
        }

        batch.end();

        // Input
        if (Gdx.input.isKeyJustPressed(Keys.UP) || Gdx.input.isKeyJustPressed(Keys.W))
            selected = (selected + ITEMS.length - 1) % ITEMS.length;
        if (Gdx.input.isKeyJustPressed(Keys.DOWN) || Gdx.input.isKeyJustPressed(Keys.S))
            selected = (selected + 1) % ITEMS.length;
        if (Gdx.input.isKeyJustPressed(Keys.ESCAPE))
            game.setScreen(gameScreen);
        if (Gdx.input.isKeyJustPressed(Keys.ENTER) || Gdx.input.isKeyJustPressed(Keys.SPACE)) {
            if (selected == 0) game.setScreen(gameScreen);
            else               game.setScreen(new MainMenuScreen(game));
        }
    }

    private void drawCentred(String text, float y) {
        com.badlogic.gdx.graphics.g2d.GlyphLayout gl = new com.badlogic.gdx.graphics.g2d.GlyphLayout(font, text);
        font.draw(batch, text, (Constants.VIRTUAL_WIDTH - gl.width) / 2f, y);
    }

    @Override public void resize(int w, int h) { game.viewport.update(w, h, true); }

    @Override
    public void dispose() {
        super.dispose();
        sr.dispose();
    }
}
