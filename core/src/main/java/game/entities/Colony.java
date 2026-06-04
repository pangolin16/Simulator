package game.entities;

import com.badlogic.gdx.math.MathUtils;
import game.Constants;
import java.util.ArrayList;
import java.util.List;

public class Colony extends Entity {

    public enum Type { ANT_MOUND, TERMITE_HILL }
    public enum State { IDLE, RAIDED, RESPAWNING }

    public final Type type;
    private State state = State.IDLE;
    private float stateTimer = 0f;
    private float respawnTimer = 0f;

    /** Insects currently swarming from this colony */
    public final List<Insect> swarm = new ArrayList<>();
    private int   totalHungerAvailable;
    private float damageTick = 0f;   // termites deal damage over time while raiding

    public Colony(Type type, float wx, float wy) {
        super(wx - 12, wy - 12, 24, 24);
        this.type = type;
        totalHungerAvailable = (type == Type.ANT_MOUND)
            ? MathUtils.random(30, 60)
            : MathUtils.random(50, 80);
    }

    public State getState() { return state; }
    public boolean isAlive() { return state != State.RESPAWNING; }

    public void update(float delta) {
        swarm.removeIf(i -> i.getState() == Insect.State.EATEN);

        if (state == State.RAIDED) {
            stateTimer -= delta;
            if (stateTimer <= 0 || swarm.isEmpty()) {
                state = State.RESPAWNING;
                respawnTimer = Constants.COLONY_RESPAWN_TIME;
                swarm.clear();
            }
        } else if (state == State.RESPAWNING) {
            respawnTimer -= delta;
            if (respawnTimer <= 0) {
                state = State.IDLE;
                totalHungerAvailable = (type == Type.ANT_MOUND)
                    ? MathUtils.random(30, 60)
                    : MathUtils.random(50, 80);
            }
        }
    }

    /** Called by GameScreen when tongue overlaps colony. Returns true on first activation. */
    public boolean startRaid() {
        if (state != State.IDLE) return false;
        state = State.RAIDED;
        stateTimer = Constants.COLONY_RAID_DURATION;
        spawnSwarm();
        return true;
    }

    private void spawnSwarm() {
        int count = MathUtils.random(5, 10);
        InsectType insType = (type == Type.ANT_MOUND) ? InsectType.ANT : InsectType.TERMITE;
        for (int i = 0; i < count; i++) {
            float angle = MathUtils.random(0f, MathUtils.PI2);
            float r     = MathUtils.random(8f, Constants.COLONY_SWARM_RADIUS);
            Insect ins  = new Insect(insType, centerX() + MathUtils.cos(angle) * r,
                                              centerY() + MathUtils.sin(angle) * r);
            ins.fromColony = true;
            swarm.add(ins);
        }
    }

    /** Damage dealt to player per second when RAIDED (termite hills only). */
    public float getRaidDamagePerSecond() {
        return (type == Type.TERMITE_HILL && state == State.RAIDED) ? 3f : 0f;
    }
}
