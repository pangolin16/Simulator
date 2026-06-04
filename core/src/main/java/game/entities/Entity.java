package game.entities;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public abstract class Entity {

    public float x, y;
    public float vx, vy;
    public boolean alive = true;

    protected final Rectangle bounds = new Rectangle();
    public float width, height;

    public Entity(float x, float y, float width, float height) {
        this.x = x; this.y = y;
        this.width = width; this.height = height;
        syncBounds();
    }

    protected void syncBounds() {
        bounds.set(x, y, width, height);
    }

    public Rectangle getBounds() {
        syncBounds();
        return bounds;
    }

    public float centerX() { return x + width  * 0.5f; }
    public float centerY() { return y + height * 0.5f; }

    public float distanceTo(Entity other) {
        float dx = centerX() - other.centerX();
        float dy = centerY() - other.centerY();
        return (float)Math.sqrt(dx * dx + dy * dy);
    }

    public float distanceTo(float wx, float wy) {
        float dx = centerX() - wx;
        float dy = centerY() - wy;
        return (float)Math.sqrt(dx * dx + dy * dy);
    }

    protected void moveToward(float tx, float ty, float speed, float delta) {
        float dx = tx - centerX();
        float dy = ty - centerY();
        float len = (float)Math.sqrt(dx * dx + dy * dy);
        if (len < 1f) return;
        vx = (dx / len) * speed;
        vy = (dy / len) * speed;
        x += vx * delta;
        y += vy * delta;
        syncBounds();
    }

    protected static float angle(float dx, float dy) {
        return (float)Math.toDegrees(Math.atan2(dy, dx));
    }
}
