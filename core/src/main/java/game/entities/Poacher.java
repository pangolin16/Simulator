package game.entities;

import game.Constants;
import game.world.World;

public class Poacher extends Predator {

    private float netCooldownTimer = 0f;
    public  boolean netFlying      = false;
    public  float   netX, netY;
    private float   netTimer       = 0f;

    public Poacher(float x, float y) {
        super(x, y, 10f, 14f);
        normalSpeed    = Constants.POACHER_SPEED;
        chaseSpeed     = Constants.POACHER_SPEED * 1.2f;
        viewDistance   = Constants.POACHER_DETECT_RANGE;
        attackRange    = Constants.POACHER_NET_RANGE;
        damage         = 0f; // net deals stun, not direct damage
        attackCooldown = Constants.POACHER_NET_COOLDOWN;
    }

    @Override
    public void update(float delta, Player player, World world) {
        if (!alive || stunned) { super.update(delta, player, world); return; }
        if (netCooldownTimer > 0) netCooldownTimer -= delta;
        if (netFlying) {
            netTimer -= delta;
            if (netTimer <= 0) netFlying = false;
        }

        // Proximity-based detection (no LOS needed)
        float dist = distanceTo(player);
        if (dist < viewDistance && (getState() == PredatorState.IDLE || getState() == PredatorState.PATROL)) {
            transition(PredatorState.CHASE);
        }

        super.update(delta, player, world);
    }

    @Override
    protected void doAttack(float delta, Player player) {
        if (netCooldownTimer <= 0) {
            // Throw net — stuns player
            netFlying  = true;
            netX       = player.centerX();
            netY       = player.centerY();
            netTimer   = 0.5f;
            player.stun(Constants.STUN_DURATION);
            netCooldownTimer = attackCooldown;
        }
        if (distanceTo(player) > attackRange * 1.5f) transition(PredatorState.CHASE);
    }
}
