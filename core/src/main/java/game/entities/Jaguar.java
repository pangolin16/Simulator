package game.entities;

import game.Constants;
import game.world.World;

public class Jaguar extends Predator {

    public Jaguar(float x, float y) {
        super(x, y, 14f, 14f);
        normalSpeed   = Constants.JAGUAR_SPEED;
        chaseSpeed    = Constants.JAGUAR_CHASE_SPEED;
        viewDistance  = Constants.JAGUAR_SIGHT;
        attackRange   = Constants.JAGUAR_ATTACK_RANGE;
        damage        = Constants.JAGUAR_DAMAGE;
        attackCooldown = Constants.JAGUAR_ATTACK_COOLDOWN;
    }

    @Override
    public void update(float delta, Player player, World world) {
        // Jaguars are more aggressive at night — caller sets aggressionScale
        float dist = distanceTo(player);
        if (dist < viewDistance * aggressionScale && getState() == PredatorState.PATROL) {
            if (canSee(player, world)) alert();
        }
        super.update(delta, player, world);
    }
}
