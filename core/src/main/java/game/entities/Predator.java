package game.entities;

import com.badlogic.gdx.math.MathUtils;
import game.world.World;

public abstract class Predator extends Entity {

    protected PredatorState state = PredatorState.IDLE;
    protected float stateTimer   = 0f;

    protected final float homeX, homeY;
    protected float patrolX, patrolY;

    protected float normalSpeed;
    protected float chaseSpeed;
    public    float viewDistance;
    protected float attackRange;
    protected float damage;
    protected float attackCooldown;
    protected float attackTimer = 0f;

    public boolean stunned    = false;
    public float   stunTimer  = 0f;

    /** Scale factor applied to aggression when season is DRY or it is night */
    public float aggressionScale = 1f;

    public Predator(float x, float y, float w, float h) {
        super(x, y, w, h);
        homeX = centerX();
        homeY = centerY();
        pickPatrolTarget();
    }

    public PredatorState getState() { return state; }

    public void update(float delta, Player player, World world) {
        if (!alive) return;
        if (stunned) {
            stunTimer -= delta;
            if (stunTimer <= 0) stunned = false;
            return;
        }
        if (attackTimer > 0) attackTimer -= delta;
        stateTimer += delta;

        switch (state) {
            case IDLE:   doIdle(delta);                break;
            case PATROL: doPatrol(delta, world);       break;
            case ALERT:  doAlert(delta, player, world); break;
            case CHASE:  doChase(delta, player, world); break;
            case ATTACK: doAttack(delta, player);      break;
            case RETURN: doReturn(delta);               break;
        }
    }

    protected void doIdle(float delta) {
        if (stateTimer > MathUtils.random(1f, 3f)) transition(PredatorState.PATROL);
    }

    protected void doPatrol(float delta, World world) {
        float d = distanceTo(patrolX, patrolY);
        if (d < 8f) {
            pickPatrolTarget();
            transition(PredatorState.IDLE);
            return;
        }
        moveToward(patrolX, patrolY, normalSpeed, delta);
        if (world != null) resolveCollision(world);
    }

    protected void doAlert(float delta, Player player, World world) {
        float dist = distanceTo(player);
        if (dist < viewDistance * aggressionScale && canSee(player, world)) {
            transition(PredatorState.CHASE);
        } else if (stateTimer > 2f) {
            transition(PredatorState.PATROL);
        }
    }

    protected void doChase(float delta, Player player, World world) {
        float dist = distanceTo(player);
        if (dist <= attackRange) {
            transition(PredatorState.ATTACK);
            return;
        }
        if (dist > viewDistance * aggressionScale * 1.5f) {
            transition(PredatorState.RETURN);
            return;
        }
        moveToward(player.centerX(), player.centerY(), chaseSpeed, delta);
        if (world != null) resolveCollision(world);
    }

    protected void doAttack(float delta, Player player) {
        if (attackTimer <= 0) {
            player.takeDamage(damage);
            attackTimer = attackCooldown;
        }
        if (distanceTo(player) > attackRange * 1.5f) transition(PredatorState.CHASE);
    }

    protected void doReturn(float delta) {
        float d = distanceTo(homeX, homeY);
        if (d < 8f) { transition(PredatorState.IDLE); return; }
        moveToward(homeX, homeY, normalSpeed, delta);
    }

    /** Called by GameScreen when player enters detection range */
    public void alert() {
        if (state == PredatorState.IDLE || state == PredatorState.PATROL)
            transition(PredatorState.ALERT);
    }

    protected boolean canSee(Player player, World world) {
        if (world == null) return true;
        return world.hasLineOfSight(centerX(), centerY(), player.centerX(), player.centerY());
    }

    protected void pickPatrolTarget() {
        float angle = MathUtils.random(MathUtils.PI2);
        float r     = MathUtils.random(32f, 96f);
        patrolX = homeX + MathUtils.cos(angle) * r;
        patrolY = homeY + MathUtils.sin(angle) * r;
    }

    protected void transition(PredatorState next) {
        state = next;
        stateTimer = 0f;
    }

    protected void resolveCollision(World world) {
        if (!world.isPassable(centerX(), centerY())) {
            // Nudge back
            x -= vx * 0.05f;
            y -= vy * 0.05f;
            syncBounds();
            pickPatrolTarget();
        }
    }
}
