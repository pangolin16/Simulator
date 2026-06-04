package game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;

public class VirtualControls extends InputAdapter {

    // D-pad (bottom-left)
    private static final float DPAD_CX     = 44f;
    private static final float DPAD_CY     = 44f;
    private static final float DPAD_OUTER  = 30f;
    private static final float DPAD_INNER  = 12f;

    // Action button (bottom-right)
    private static final float ACTION_CX   = 276f;  // virtual coords
    private static final float ACTION_CY   = 36f;
    private static final float ACTION_R    = 14f;

    // Pause button (top-right)
    private static final float PAUSE_CX    = 308f;
    private static final float PAUSE_CY    = 168f;
    private static final float PAUSE_R     = 10f;

    private final Vector2 moveVec    = new Vector2();
    private boolean actionDown       = false;
    private boolean pauseJustPressed = false;

    private int dpadPointer    = -1;
    private int actionPointer  = -1;

    private float vpW, vpH;  // actual screen size for scaling

    public void resize(int screenW, int screenH) {
        vpW = screenW;
        vpH = screenH;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        float vx = screenToVX(screenX), vy = screenToVY(screenY);

        if (inCircle(vx, vy, DPAD_CX, DPAD_CY, DPAD_OUTER) && dpadPointer == -1) {
            dpadPointer = pointer;
            updateDpad(vx, vy);
        } else if (inCircle(vx, vy, ACTION_CX, ACTION_CY, ACTION_R) && actionPointer == -1) {
            actionPointer = pointer;
            actionDown = true;
        } else if (inCircle(vx, vy, PAUSE_CX, PAUSE_CY, PAUSE_R)) {
            pauseJustPressed = true;
        }
        return false;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        if (pointer == dpadPointer) {
            updateDpad(screenToVX(screenX), screenToVY(screenY));
        }
        return false;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        if (pointer == dpadPointer)   { dpadPointer = -1; moveVec.setZero(); }
        if (pointer == actionPointer) { actionPointer = -1; actionDown = false; }
        return false;
    }

    private void updateDpad(float vx, float vy) {
        float dx = vx - DPAD_CX, dy = vy - DPAD_CY;
        float len = (float)Math.sqrt(dx * dx + dy * dy);
        if (len < DPAD_INNER) { moveVec.setZero(); return; }
        moveVec.set(dx / len, dy / len);
    }

    public Vector2  getMoveVector()       { return moveVec; }
    public boolean  isActionPressed()     { return actionDown; }
    public boolean  isPauseJustPressed()  {
        boolean v = pauseJustPressed; pauseJustPressed = false; return v;
    }

    public void draw(ShapeRenderer sr) {
        sr.setColor(1f, 1f, 1f, 0.25f);
        sr.circle(DPAD_CX, DPAD_CY, DPAD_OUTER);
        sr.setColor(actionDown ? new Color(1f,0.8f,0f,0.5f) : new Color(1f,1f,1f,0.25f));
        sr.circle(ACTION_CX, ACTION_CY, ACTION_R);
        sr.setColor(1f, 1f, 1f, 0.2f);
        sr.circle(PAUSE_CX, PAUSE_CY, PAUSE_R);
    }

    // ---- Coordinate helpers ----

    private float screenToVX(int sx) { return sx / vpW  * 320f; }
    private float screenToVY(int sy) { return (1f - sy / vpH) * 180f; }

    private boolean inCircle(float px, float py, float cx, float cy, float r) {
        float dx = px - cx, dy = py - cy;
        return dx * dx + dy * dy <= r * r;
    }
}
