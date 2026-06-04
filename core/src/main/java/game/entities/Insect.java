package game.entities;

import com.badlogic.gdx.math.MathUtils;
import game.Constants;

public class Insect extends Entity {

    public enum State { WANDERING, FLEEING, EATEN, RESPAWNING }

    public final InsectType type;
    private State state = State.WANDERING;

    private float wanderTimer  = 0f;
    private float wanderAngle  = 0f;
    public  float respawnTimer = 0f;
    private final float spawnX, spawnY;
    /** True when spawned directly from a colony raid */
    public boolean fromColony = false;

    public Insect(InsectType type, float x, float y) {
        super(x, y, type.size, type.size);
        this.type   = type;
        this.spawnX = x;
        this.spawnY = y;
        wanderAngle = MathUtils.random(0f, MathUtils.PI2);
    }

    public State getState() { return state; }

    public void update(float delta, float playerCX, float playerCY) {
        if (state == State.EATEN) return;
        if (state == State.RESPAWNING) {
            respawnTimer -= delta;
            if (respawnTimer <= 0) {
                x = spawnX; y = spawnY;
                state = State.WANDERING;
                alive = true;
            }
            return;
        }

        float dx = playerCX - centerX();
        float dy = playerCY - centerY();
        float dist2 = dx * dx + dy * dy;
        float flee2 = Constants.INSECT_FLEE_RANGE * Constants.INSECT_FLEE_RANGE;

        if (dist2 < flee2) {
            state = State.FLEEING;
        } else if (state == State.FLEEING) {
            state = State.WANDERING;
        }

        if (state == State.FLEEING) {
            float len = (float)Math.sqrt(dist2);
            if (len > 0.1f) {
                vx = (-dx / len) * Constants.INSECT_FLEE_SPEED;
                vy = (-dy / len) * Constants.INSECT_FLEE_SPEED;
            }
        } else {
            wanderTimer -= delta;
            if (wanderTimer <= 0) {
                wanderAngle = MathUtils.random(0f, MathUtils.PI2);
                wanderTimer = MathUtils.random(0.8f, 2.5f);
            }
            vx = MathUtils.cos(wanderAngle) * Constants.INSECT_SPEED;
            vy = MathUtils.sin(wanderAngle) * Constants.INSECT_SPEED;
        }

        x += vx * delta;
        y += vy * delta;

        // Gentle return-to-spawn if colony insect
        if (!fromColony) {
            float homeDistX = spawnX - x;
            float homeDistY = spawnY - y;
            float homeDist2 = homeDistX * homeDistX + homeDistY * homeDistY;
            float maxRange2 = 64f * 64f;
            if (homeDist2 > maxRange2) {
                x += homeDistX * 0.02f;
                y += homeDistY * 0.02f;
            }
        }

        syncBounds();
    }

    public void eat() {
        alive = false;
        state = State.EATEN;
        if (!fromColony) {
            state = State.RESPAWNING;
            respawnTimer = MathUtils.random(Constants.INSECT_RESPAWN_MIN, Constants.INSECT_RESPAWN_MAX);
        }
    }

    public boolean isVisible() {
        return state == State.WANDERING || state == State.FLEEING;
    }
}
