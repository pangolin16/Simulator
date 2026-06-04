package game;

public class RunStats {
    public float survivalTime;
    public int   insectsEaten;
    public int   coloniesRaided;
    public int   score;
    public String causeOfDeath; // "hunger" or "attack"

    public int computeScore() {
        return (int)(survivalTime * Constants.SCORE_SURVIVAL_TICK)
             + insectsEaten  * Constants.SCORE_INSECT_BASE
             + coloniesRaided * Constants.SCORE_COLONY_RAID;
    }
}
