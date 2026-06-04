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

public class MainMenuScreen extends AbstractScreen {

    private final ShapeRenderer sr = new ShapeRenderer();
    private final BitmapFont    font;

    private static final String[] ITEMS = { "PLAY", "HIGH SCORES", "QUIT" };
    private int selected = 0;
    private float blinkTimer = 0f;

    public MainMenuScreen(AnteaterGame game) {
        super(game);
        font = game.assets.font;
    }

    @Override
    public void show() {
        super.show();
        selected = 0;
    }

    @Override
    public void render(float delta) {
        updateFade(delta);
        blinkTimer += delta;

        handleInput();

        Gdx.gl.glClearColor(0.05f, 0.12f, 0.04f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.viewport.apply();
        batch.setProjectionMatrix(game.viewport.getCamera().combined);

        // Background jungle gradient
        sr.setProjectionMatrix(game.viewport.getCamera().combined);
        sr.begin(ShapeType.Filled);
        sr.setColor(0.04f, 0.10f, 0.03f, 1f);
        sr.rect(0, 0, Constants.VIRTUAL_WIDTH, Constants.VIRTUAL_HEIGHT);
        sr.end();

        batch.begin();

        font.getData().setScale(1.2f);
        font.setColor(new Color(0.5f, 0.9f, 0.3f, 1f));
        drawCentred("ANTEATER SIMULATOR", 140f);

        font.getData().setScale(0.55f);
        font.setColor(Color.LIGHT_GRAY);
        drawCentred("A Jungle Survival Roguelike", 128f);

        font.getData().setScale(0.5f);
        for (int i = 0; i < ITEMS.length; i++) {
            boolean blink = (i == selected) && (blinkTimer % 0.8f < 0.5f);
            font.setColor(blink ? Color.WHITE : (i == selected ? Color.YELLOW : Color.LIGHT_GRAY));
            drawCentred(ITEMS[i], 95f - i * 18f);
        }

        font.getData().setScale(0.35f);
        font.setColor(new Color(0.5f, 0.5f, 0.5f, 1f));
        drawCentred("UP/DOWN to navigate, ENTER to select", 12f);

        batch.end();
        drawFade();
    }

    private void handleInput() {
        if (Gdx.input.isKeyJustPressed(Keys.UP))   selected = (selected + ITEMS.length - 1) % ITEMS.length;
        if (Gdx.input.isKeyJustPressed(Keys.DOWN))  selected = (selected + 1) % ITEMS.length;
        if (Gdx.input.isKeyJustPressed(Keys.W))     selected = (selected + ITEMS.length - 1) % ITEMS.length;
        if (Gdx.input.isKeyJustPressed(Keys.S))     selected = (selected + 1) % ITEMS.length;
        if (Gdx.input.isKeyJustPressed(Keys.ENTER) || Gdx.input.isKeyJustPressed(Keys.SPACE)) {
            switch (selected) {
                case 0: game.startNewRun(); break;
                case 1: game.setScreen(new HighScoresScreen(game)); break;
                case 2: Gdx.app.exit(); break;
            }
        }
    }

    private void drawCentred(String text, float y) {
        com.badlogic.gdx.graphics.g2d.GlyphLayout gl = new com.badlogic.gdx.graphics.g2d.GlyphLayout(font, text);
        font.draw(batch, text, (Constants.VIRTUAL_WIDTH - gl.width) / 2f, y);
    }

    @Override
    public void resize(int w, int h) { game.viewport.update(w, h, true); }

    @Override
    public void dispose() {
        super.dispose();
        sr.dispose();
    }
}
