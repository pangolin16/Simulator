package game.systems;

import com.badlogic.gdx.math.Vector2;
import game.ui.VirtualControls;

public class AndroidInputHandler implements InputHandler {

    private final VirtualControls controls;

    public AndroidInputHandler(VirtualControls controls) {
        this.controls = controls;
    }

    @Override
    public Vector2 getMoveVector() {
        return controls.getMoveVector();
    }

    @Override
    public boolean isActionPressed() {
        return controls.isActionPressed();
    }

    @Override
    public boolean isPauseJustPressed() {
        return controls.isPauseJustPressed();
    }
}
