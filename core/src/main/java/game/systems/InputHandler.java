package game.systems;

import com.badlogic.gdx.math.Vector2;

public interface InputHandler {
    /** Normalised movement vector (may be zero-length when not moving). */
    Vector2 getMoveVector();
    /** True while the tongue / action button is held. */
    boolean isActionPressed();
    /** True on the frame the pause key is pressed. */
    boolean isPauseJustPressed();
}
