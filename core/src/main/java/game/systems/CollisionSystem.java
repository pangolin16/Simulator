package game.systems;

import com.badlogic.gdx.math.Rectangle;
import game.entities.*;
import java.util.List;

public class CollisionSystem {

    private final Rectangle tmp = new Rectangle();

    /** Check tongue vs insects; eat any that overlap and return total hunger gained. */
    public float checkTongueVsInsects(Player player, List<Insect> insects) {
        if (!player.isTongueActive()) return 0f;
        Rectangle tongue = player.getTongueBounds();
        float gained = 0f;
        for (Insect ins : insects) {
            if (!ins.isVisible()) continue;
            if (tongue.overlaps(ins.getBounds())) {
                gained += ins.type.hungerValue;
                player.insectsEaten++;
                ins.eat();
            }
        }
        return gained;
    }

    /** Check tongue vs colony; returns true if colony was raided. */
    public boolean checkTongueVsColony(Player player, Colony colony) {
        if (!player.isTongueActive()) return false;
        if (!colony.isAlive()) return false;
        return player.getTongueBounds().overlaps(colony.getBounds());
    }

    /** Check all predators vs player for alert and attack triggers. */
    public void checkPredatorsVsPlayer(List<Predator> predators, Player player,
                                       game.world.World world) {
        for (Predator pred : predators) {
            if (!pred.alive || pred.stunned) continue;
            float dist = pred.distanceTo(player);
            if (dist < pred.viewDistance * pred.aggressionScale) {
                pred.alert();
            }
        }
    }
}
