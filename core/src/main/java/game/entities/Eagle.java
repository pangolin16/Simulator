package game.entities;

import game.Constants;
import game.world.TileType;
import game.world.World;

public class Eagle extends Predator {

    public enum DiveState { SOARING, TELEGRAPHING, DIVING }
    private DiveState diveState = DiveState.SOARING;
    private float     diveTimer = 0f;
    private float     diveTargetX, diveTargetY;

    /** Shadow position shown 1.5s before strike */
    public float shadowX, shadowY;
    public boolean shadowVisible = false;

    public Eagle(float x, float y) {
        super(x, y, 14f, 10f);
        normalSpeed    = Constants.EAGLE_SPEED;
        chaseSpeed     = Constants.EAGLE_SPEED * 1.5f;
        viewDistance   = Constants.EAGLE_SIGHT;
        attackRange    = Constants.EAGLE_ATTACK_RANGE;
        damage         = Constants.EAGLE_DAMAGE;
        attackCooldown = Constants.EAGLE_ATTACK_COOLDOWN;
    }

    @Override
    public void update(float delta, Player player, World world) {
        if (!alive || stunned) { super.update(delta, player, world); return; }

        // Eagles are blocked by canopy
        if (world != null) {
            TileType below = world.getTileAt(player.centerX(), player.centerY());
            if (below == TileType.CANOPY || below == TileType.DENSE_BUSH) {
                if (getState() == PredatorState.CHASE || getState() == PredatorState.ALERT) {
                    transition(PredatorState.RETURN);
                }
                shadowVisible = false;
                super.update(delta, player, world);
                return;
            }
        }

        // Telegraph dive
        if (getState() == PredatorState.CHASE && diveState == DiveState.SOARING) {
            float dist = distanceTo(player);
            if (dist < viewDistance) {
                diveState = DiveState.TELEGRAPHING;
                diveTimer = Constants.EAGLE_DIVE_TELEGRAPH;
                diveTargetX = player.centerX();
                diveTargetY = player.centerY();
                shadowX = diveTargetX;
                shadowY = diveTargetY;
                shadowVisible = true;
            }
        }

        if (diveState == DiveState.TELEGRAPHING) {
            diveTimer -= delta;
            shadowX = player.centerX();
            shadowY = player.centerY();
            if (diveTimer <= 0) {
                diveState = DiveState.DIVING;
                x = shadowX - width / 2f;
                y = shadowY - height / 2f;
                syncBounds();
                shadowVisible = false;
            }
        }

        if (diveState == DiveState.DIVING) {
            player.takeDamage(damage);
            diveState = DiveState.SOARING;
            transition(PredatorState.RETURN);
            attackTimer = attackCooldown;
            return;
        }

        // Normal patrol detection
        if (getState() == PredatorState.PATROL || getState() == PredatorState.IDLE) {
            if (distanceTo(player) < viewDistance) {
                transition(PredatorState.CHASE);
            }
        }

        super.update(delta, player, world);
    }
}
