package game;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import game.audio.AudioManager;
import game.screens.GameScreen;
import game.screens.MainMenuScreen;

public class AnteaterGame extends Game {

    public SpriteBatch   batch;
    public ExtendViewport viewport;
    public GameAssets    assets;
    public AudioManager  audio;

    @Override
    public void create() {
        batch    = new SpriteBatch();
        viewport = new ExtendViewport(Constants.VIRTUAL_WIDTH, Constants.VIRTUAL_HEIGHT);
        assets   = new GameAssets();
        assets.create();
        audio    = new AudioManager();
        audio.create();

        setScreen(new MainMenuScreen(this));
    }

    public void startNewRun() {
        setScreen(new GameScreen(this));
    }

    // ---- High-score persistence ----

    public void saveScore(int score) {
        Preferences prefs = Gdx.app.getPreferences(Constants.PREF_HIGH_SCORES);
        int[] scores = getHighScores();
        // Insert score in sorted position
        int[] updated = new int[Constants.HIGH_SCORES_COUNT];
        boolean inserted = false;
        int ui = 0;
        for (int i = 0; i < scores.length && ui < updated.length; i++) {
            if (!inserted && score > scores[i]) {
                updated[ui++] = score;
                inserted = true;
            }
            if (ui < updated.length) updated[ui++] = scores[i];
        }
        if (!inserted && ui < updated.length) updated[ui] = score;

        for (int i = 0; i < updated.length; i++) {
            prefs.putInteger("score_" + i, updated[i]);
        }
        prefs.flush();
    }

    public int[] getHighScores() {
        Preferences prefs = Gdx.app.getPreferences(Constants.PREF_HIGH_SCORES);
        int[] scores = new int[Constants.HIGH_SCORES_COUNT];
        for (int i = 0; i < scores.length; i++) {
            scores[i] = prefs.getInteger("score_" + i, 0);
        }
        return scores;
    }

    @Override
    public void render() {
        super.render();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        super.resize(width, height);
    }

    @Override
    public void dispose() {
        batch.dispose();
        assets.dispose();
        audio.dispose();
        super.dispose();
    }
}
