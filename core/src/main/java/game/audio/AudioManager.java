package game.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.math.MathUtils;

/**
 * Loads and plays all game audio.  Missing asset files are silently ignored so
 * the game functions without audio in the prototype stage.
 */
public class AudioManager {

    private float masterVol = 1f;
    private float musicVol  = 0.6f;
    private float sfxVol    = 1f;

    // Music tracks
    private Music dayMusic, nightMusic, stormMusic;
    private Music currentMusic;
    private float musicFade = 0f;

    // SFX
    private Sound sfxTongue, sfxEat, sfxHurt, sfxDeath;
    private Sound sfxRain, sfxThunder;

    public void create() {
        dayMusic   = tryLoadMusic("audio/music/jungle_day.ogg");
        nightMusic = tryLoadMusic("audio/music/jungle_night.ogg");
        stormMusic = tryLoadMusic("audio/music/storm_ambience.ogg");

        sfxTongue  = tryLoadSound("audio/sfx/tongue.ogg");
        sfxEat     = tryLoadSound("audio/sfx/eat.ogg");
        sfxHurt    = tryLoadSound("audio/sfx/hurt.ogg");
        sfxDeath   = tryLoadSound("audio/sfx/death.ogg");
        sfxRain    = tryLoadSound("audio/sfx/rain.ogg");
        sfxThunder = tryLoadSound("audio/sfx/thunder.ogg");
    }

    public void update(float delta, boolean isNight, boolean isStorm) {
        Music target = isStorm ? stormMusic : (isNight ? nightMusic : dayMusic);
        if (target != currentMusic) crossfade(target, delta);
        if (currentMusic != null) {
            musicFade = MathUtils.clamp(musicFade + delta, 0, 1);
            currentMusic.setVolume(musicFade * musicVol * masterVol);
        }
    }

    private void crossfade(Music next, float delta) {
        if (currentMusic != null) currentMusic.stop();
        currentMusic = next;
        musicFade = 0;
        if (currentMusic != null) { currentMusic.setLooping(true); currentMusic.play(); }
    }

    public void playTongue()   { play(sfxTongue);  }
    public void playEat()      { play(sfxEat);     }
    public void playHurt()     { play(sfxHurt);    }
    public void playDeath()    { play(sfxDeath);   }
    public void playThunder()  { play(sfxThunder); }

    private void play(Sound s) {
        if (s != null) s.play(sfxVol * masterVol);
    }

    public void stopMusic() {
        if (currentMusic != null) currentMusic.stop();
    }

    public void setMasterVolume(float v) { masterVol = MathUtils.clamp(v, 0, 1); }
    public void setMusicVolume (float v) { musicVol  = MathUtils.clamp(v, 0, 1); }
    public void setSfxVolume   (float v) { sfxVol    = MathUtils.clamp(v, 0, 1); }

    public void dispose() {
        dispose(dayMusic); dispose(nightMusic); dispose(stormMusic);
        dispose(sfxTongue); dispose(sfxEat); dispose(sfxHurt);
        dispose(sfxDeath);  dispose(sfxRain); dispose(sfxThunder);
    }

    private void dispose(com.badlogic.gdx.utils.Disposable d) { if (d != null) d.dispose(); }

    private Music tryLoadMusic(String path) {
        try { return Gdx.audio.newMusic(Gdx.files.internal(path)); }
        catch (Exception e) { return null; }
    }

    private Sound tryLoadSound(String path) {
        try { return Gdx.audio.newSound(Gdx.files.internal(path)); }
        catch (Exception e) { return null; }
    }
}
