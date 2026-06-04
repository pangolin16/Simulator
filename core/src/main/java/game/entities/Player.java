package game.entities;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import game.Constants;
import game.systems.InputHandler;
import game.world.TileType;
import game.world.World;

public class Player extends Entity {

    public enum Direction { RIGHT, LEFT, UP, DOWN }

    private float hunger = Constants.HUNGER_MAX;
    private float health = Constants.HEALTH_MAX;

    private float tongueTimer    = 0f;
    private boolean tongueActive = false;
    private final Rectangle tongueBounds = new Rectangle();
    private Direction facing = Direction.RIGHT;

    private float stunTimer = 0f;
    public  boolean stunned = false;

    private boolean hurtFlash     = false;
    private float   hurtFlashTimer = 0f;

    // runtime stats
    public int   insectsEaten   = 0;
    public int   coloniesRaided = 0;
    public float survivalTime   = 0f;

    private static final float HURT_FLASH_DURATION = 0.2f;

    public Player(float x, float y) {
        super(x, y, Constants.PLAYER_SIZE, Constants.PLAYER_SIZE);
    }

    public float getHunger()    { return hunger; }
    public float getHealth()    { return health; }
    public boolean isDead()     { return hunger <= 0 || health <= 0; }
    public String causeOfDeath(){ return hunger <= 0 ? "hunger" : "attack"; }
    public boolean isHurtFlash(){ return hurtFlash; }

    public Rectangle getTongueBounds() { return tongueBounds; }
    public boolean   isTongueActive()  { return tongueActive; }
    public Direction getFacing()       { return facing; }

    public void update(float delta, InputHandler input, World world) {
        survivalTime += delta;

        // Stun
        if (stunned) {
            stunTimer -= delta;
            if (stunTimer <= 0) stunned = false;
        }

        if (hurtFlash) {
            hurtFlashTimer -= delta;
            if (hurtFlashTimer <= 0) hurtFlash = false;
        }

        // Hunger depletion
        hunger -= Constants.HUNGER_DEPLETION * delta;
        hunger = MathUtils.clamp(hunger, 0, Constants.HUNGER_MAX);

        if (isDead()) return;

        if (!stunned) {
            handleMovement(delta, input, world);
            handleTongue(delta, input);
        }
    }

    private void handleMovement(float delta, InputHandler input, World world) {
        com.badlogic.gdx.math.Vector2 mv = input.getMoveVector();
        if (mv.len2() < 0.01f) { vx = 0; vy = 0; return; }
        mv.nor();

        // Update facing direction
        if (Math.abs(mv.x) >= Math.abs(mv.y)) {
            facing = mv.x > 0 ? Direction.RIGHT : Direction.LEFT;
        } else {
            facing = mv.y > 0 ? Direction.UP : Direction.DOWN;
        }

        // Speed — tile + weather multipliers applied by caller via setSpeedMult
        float tileSpeed = world.getSpeedMultiplier(centerX(), centerY());
        float speed = Constants.PLAYER_SPEED * tileSpeed;

        float nx = x + mv.x * speed * delta;
        float ny = y + mv.y * speed * delta;

        // AABB slide collision
        float half = Constants.PLAYER_SIZE / 2f;

        if (world.isPassable(nx + half, centerY()) && world.isPassable(nx + Constants.PLAYER_SIZE - half, centerY())) {
            x = nx;
        }
        if (world.isPassable(centerX(), ny + half) && world.isPassable(centerX(), ny + Constants.PLAYER_SIZE - half)) {
            y = ny;
        }

        vx = mv.x * speed;
        vy = mv.y * speed;
        syncBounds();
    }

    private void handleTongue(float delta, InputHandler input) {
        tongueTimer -= delta;
        if (tongueActive && tongueTimer <= Constants.TONGUE_COOLDOWN - Constants.TONGUE_DURATION) {
            tongueActive = false;
        }
        if (input.isActionPressed() && tongueTimer <= 0) {
            tongueActive = true;
            tongueTimer  = Constants.TONGUE_COOLDOWN;
            updateTongueBounds();
        }
        if (tongueActive) updateTongueBounds();
    }

    private void updateTongueBounds() {
        float tw = Constants.TONGUE_RANGE;
        float th = Constants.TONGUE_WIDTH;
        float cx = centerX(), cy = centerY();
        switch (facing) {
            case RIGHT: tongueBounds.set(cx,          cy - th/2, tw, th); break;
            case LEFT:  tongueBounds.set(cx - tw,     cy - th/2, tw, th); break;
            case UP:    tongueBounds.set(cx - th/2,   cy,        th, tw); break;
            case DOWN:  tongueBounds.set(cx - th/2,   cy - tw,   th, tw); break;
        }
    }

    public void feed(float hungerValue) {
        hunger = MathUtils.clamp(hunger + hungerValue, 0, Constants.HUNGER_MAX);
    }

    public void takeDamage(float amount) {
        health -= amount;
        health  = Math.max(0, health);
        hurtFlash      = true;
        hurtFlashTimer = HURT_FLASH_DURATION;
    }

    public void stun(float duration) {
        stunned    = true;
        stunTimer  = duration;
    }

    public void setWeatherSpeedMult(float mult) {
        // Stored for external reference if needed; actual usage is inline in movement
    }
}
