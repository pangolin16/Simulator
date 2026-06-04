package game.systems;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.math.Vector2;

public class DesktopInputHandler implements InputHandler {

    private final Vector2 moveVec = new Vector2();

    @Override
    public Vector2 getMoveVector() {
        float dx = 0, dy = 0;
        if (Gdx.input.isKeyPressed(Keys.W) || Gdx.input.isKeyPressed(Keys.UP))    dy += 1;
        if (Gdx.input.isKeyPressed(Keys.S) || Gdx.input.isKeyPressed(Keys.DOWN))  dy -= 1;
        if (Gdx.input.isKeyPressed(Keys.A) || Gdx.input.isKeyPressed(Keys.LEFT))  dx -= 1;
        if (Gdx.input.isKeyPressed(Keys.D) || Gdx.input.isKeyPressed(Keys.RIGHT)) dx += 1;
        return moveVec.set(dx, dy);
    }

    @Override
    public boolean isActionPressed() {
        return Gdx.input.isKeyPressed(Keys.SPACE);
    }

    @Override
    public boolean isPauseJustPressed() {
        return Gdx.input.isKeyJustPressed(Keys.ESCAPE);
    }
}
