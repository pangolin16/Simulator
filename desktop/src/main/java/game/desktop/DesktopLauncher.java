package game.desktop;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import game.AnteaterGame;
import game.Constants;

public class DesktopLauncher {
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Anteater Simulator");
        config.setWindowedMode(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);
        config.setResizable(true);
        config.setForegroundFPS(60);
        config.useVsync(true);
        // Nearest-neighbour filtering handled per-texture in GameAssets
        new Lwjgl3Application(new AnteaterGame(), config);
    }
}
