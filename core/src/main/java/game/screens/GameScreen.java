package game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import game.*;
import game.audio.AudioManager;
import game.entities.*;
import game.systems.*;
import game.ui.HUD;
import game.ui.VirtualControls;
import game.world.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

public class GameScreen extends AbstractScreen {

    // ---- World & entities ----
    private World            world;
    private Player           player;
    private final List<Insect>   insects   = new ArrayList<>();
    private final List<Colony>   colonies  = new ArrayList<>();
    private final List<Predator> predators = new ArrayList<>();

    // ---- Systems ----
    private InputHandler     input;
    private CollisionSystem  collision;
    private HUD              hud;
    private VirtualControls  virtualControls;

    // ---- Camera ----
    private OrthographicCamera worldCamera;
    private ExtendViewport     worldViewport;

    // ---- Day/Night ----
    private float dayTime         = 0f;
    private float[] ambientRgb    = {1f, 1f, 1f};
    private ShaderProgram nightShader;
    private boolean shaderValid   = false;

    // ---- Weather / Season ----
    private WeatherState weather       = WeatherState.CLEAR;
    private float        weatherTimer  = 0f;
    private float        weatherDuration = randomWeatherDuration();
    private Season       season;
    private float        seasonTimer   = 0f;

    // ---- Game state ----
    private float survivalTime    = 0f;
    private float scoreAccum      = 0f;
    private int   score           = 0;
    private float poacherSpawnTimer = 0f;
    private float predatorScaleTimer = 0f;
    private boolean gameOver      = false;
    private float thunderTimer    = 0f;
    private float lightningFlash  = 0f;

    // ---- Rendering ----
    private final ShapeRenderer sr = new ShapeRenderer();
    private final List<Entity>  renderList = new ArrayList<>();

    // Scratch rect for culling
    private final Rectangle cullRect = new Rectangle();

    // ---- Android ----
    public static boolean isAndroid = false;

    public GameScreen(AnteaterGame game) {
        super(game);
    }

    @Override
    public void show() {
        super.show();

        long seed = System.currentTimeMillis();
        world  = new World(seed);
        player = new Player(8 * Constants.TILE_SIZE, 8 * Constants.TILE_SIZE);

        season = Season.values()[MathUtils.random(Season.values().length - 1)];

        collision = new CollisionSystem();

        // Virtual controls (Android)
        virtualControls = new VirtualControls();
        if (isAndroid) {
            Gdx.input.setInputProcessor(virtualControls);
            input = new AndroidInputHandler(virtualControls);
        } else {
            input = new DesktopInputHandler();
        }

        hud = new HUD();

        // World camera
        worldCamera = new OrthographicCamera();
        worldViewport = new ExtendViewport(Constants.VIRTUAL_WIDTH, Constants.VIRTUAL_HEIGHT, worldCamera);
        worldViewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), false);

        // Night shader
        initShader();

        // Spawn initial insects
        spawnInitialInsects();
    }

    // ------------------------------------------------------------------ render

    @Override
    public void render(float delta) {
        if (gameOver) return;

        delta = Math.min(delta, 0.05f);  // cap to avoid death-spiral

        update(delta);

        if (player.isDead()) {
            triggerDeath();
            return;
        }

        draw();
        drawFade();
    }

    // ------------------------------------------------------------------ update

    private void update(float delta) {
        survivalTime += delta;
        poacherSpawnTimer += delta;
        predatorScaleTimer += delta;

        updateDayNight(delta);
        updateWeather(delta);
        updateSeason(delta);

        // Follow-camera: update world before ticking entities
        world.updateLoadedChunks(player.centerX(), player.centerY());
        consumeNewChunks();

        player.update(delta, input, world);

        updateInsects(delta);
        updateColonies(delta);
        updatePredators(delta);

        handleCombat(delta);
        handlePoacherSpawn();
        handlePredatorScale();

        // Score accumulation
        scoreAccum += Constants.SCORE_SURVIVAL_TICK * delta;
        score = (int)scoreAccum
              + player.insectsEaten   * Constants.SCORE_INSECT_BASE
              + player.coloniesRaided * Constants.SCORE_COLONY_RAID;

        if (input.isPauseJustPressed()) {
            game.setScreen(new PauseScreen(game, this));
        }
    }

    private void updateDayNight(float delta) {
        dayTime += delta;
        float t = (dayTime % Constants.DAY_CYCLE_DURATION);
        boolean night = (t >= Constants.NIGHT_START);

        float brightness;
        if (t < Constants.DAY_START) {
            brightness = MathUtils.map(Constants.DAWN_START, Constants.DAY_START, 0.25f, 1f, t);
        } else if (t < Constants.DUSK_START) {
            brightness = 1f;
        } else if (t < Constants.NIGHT_START) {
            brightness = MathUtils.map(Constants.DUSK_START, Constants.NIGHT_START, 1f, 0.2f, t);
        } else {
            brightness = 0.2f;
        }

        ambientRgb[0] = brightness;
        ambientRgb[1] = brightness * (night ? 0.85f : 1f);
        ambientRgb[2] = brightness * (night ? 1.20f : 1f);

        // Jaguar aggression boost at night
        for (Predator p : predators) {
            if (p instanceof Jaguar) p.aggressionScale = night ? 1.4f : 1f;
        }

        // Update music
        game.audio.update(delta, night, weather == WeatherState.STORM);
    }

    private void updateWeather(float delta) {
        weatherTimer += delta;
        if (thunderTimer > 0) {
            thunderTimer -= delta;
            lightningFlash = Math.max(0, lightningFlash - delta * 3f);
        }

        if (weatherTimer >= weatherDuration) {
            weatherTimer = 0;
            weatherDuration = randomWeatherDuration();
            weather = nextWeather(weather);

            if (weather == WeatherState.STORM) {
                // Scare predators back home
                for (Predator p : predators) {
                    if (!(p instanceof Eagle)) {
                        p.stunned = true;
                        p.stunTimer = MathUtils.random(4f, 10f);
                    }
                }
                scheduleThunder();
            }
        }

        // Repeated thunder during storm
        if (weather == WeatherState.STORM) {
            thunderTimer -= delta;
            if (thunderTimer <= 0) scheduleThunder();
        }
    }

    private void scheduleThunder() {
        thunderTimer = MathUtils.random(3f, 8f);
        lightningFlash = 0.4f;
        game.audio.playThunder();
    }

    private void updateSeason(float delta) {
        seasonTimer += delta;
        if (seasonTimer >= Constants.SEASON_DURATION) {
            seasonTimer = 0;
            season = Season.values()[(season.ordinal() + 1) % Season.values().length];
        }
    }

    private void consumeNewChunks() {
        for (Chunk chunk : world.newlyLoadedChunks) {
            for (Chunk.POI poi : chunk.pois) {
                switch (poi.type) {
                    case ANT_MOUND:
                        colonies.add(new Colony(Colony.Type.ANT_MOUND, poi.wx, poi.wy));
                        break;
                    case TERMITE_HILL:
                        colonies.add(new Colony(Colony.Type.TERMITE_HILL, poi.wx, poi.wy));
                        break;
                    case JAGUAR_SPAWN:
                        if (predators.size() < Constants.MAX_PREDATORS)
                            predators.add(new Jaguar(poi.wx, poi.wy));
                        break;
                    case EAGLE_SPAWN:
                        if (predators.size() < Constants.MAX_PREDATORS)
                            predators.add(new Eagle(poi.wx, poi.wy));
                        break;
                }
            }
            // Scatter ambient insects into newly loaded chunks
            spawnInsectsForChunk(chunk);
        }
        world.newlyLoadedChunks.clear();
    }

    private void spawnInsectsForChunk(Chunk chunk) {
        if (insects.size() >= Constants.MAX_INSECTS) return;
        // Derive a consistent position from chunk address (rough)
        float bx = (chunk.hashCode() >> 4 & 0xFFF) * Constants.TILE_SIZE;
        float by = (chunk.hashCode() & 0xFFF) * Constants.TILE_SIZE;
        int count = MathUtils.random(3, 8);
        for (int i = 0; i < count && insects.size() < Constants.MAX_INSECTS; i++) {
            float ix = bx + MathUtils.random(-80f, 80f);
            float iy = by + MathUtils.random(-80f, 80f);
            if (world.isPassable(ix, iy)) {
                insects.add(new Insect(randomInsectType(), ix, iy));
            }
        }
    }

    private void spawnInitialInsects() {
        float ox = player.centerX(), oy = player.centerY();
        for (int i = 0; i < 20; i++) {
            float angle = MathUtils.random(MathUtils.PI2);
            float r     = MathUtils.random(40f, 180f);
            float ix = ox + MathUtils.cos(angle) * r;
            float iy = oy + MathUtils.sin(angle) * r;
            if (world.isPassable(ix, iy)) insects.add(new Insect(randomInsectType(), ix, iy));
        }
    }

    private void updateInsects(float delta) {
        for (Insect ins : insects) {
            ins.update(delta, player.centerX(), player.centerY());
        }
        // Prune permanently-dead colony insects
        insects.removeIf(ins -> ins.getState() == Insect.State.EATEN && ins.fromColony);
    }

    private void updateColonies(float delta) {
        for (Colony col : colonies) {
            col.update(delta);
            // Swarm insects live in colony.swarm, also update them
            for (Insect ins : col.swarm) {
                ins.update(delta, player.centerX(), player.centerY());
            }
        }
    }

    private void updatePredators(float delta) {
        for (Predator pred : predators) {
            pred.update(delta, player, world);
        }
    }

    private void handleCombat(float delta) {
        // Tongue vs individual insects
        float gained = collision.checkTongueVsInsects(player, insects);
        if (gained > 0) {
            player.feed(gained);
            game.audio.playEat();
        }

        // Tongue vs colony swarm insects
        for (Colony col : colonies) {
            float cg = collision.checkTongueVsInsects(player, col.swarm);
            if (cg > 0) {
                player.feed(cg);
                game.audio.playEat();
            }
            // Tongue touches colony itself → start raid
            if (collision.checkTongueVsColony(player, col)) {
                if (col.startRaid()) {
                    player.coloniesRaided++;
                    game.audio.playTongue();
                }
            }
            // Termite colony damage
            float raidDmg = col.getRaidDamagePerSecond() * delta;
            if (raidDmg > 0 && player.getBounds().overlaps(col.getBounds())) {
                player.takeDamage(raidDmg);
            }
        }

        // Predators vs player (handled in Predator.doAttack via player.takeDamage)
        // Play hurt SFX if player just got hit
        if (player.isHurtFlash()) game.audio.playHurt();
    }

    private void handlePoacherSpawn() {
        if (poacherSpawnTimer >= Constants.POACHER_SPAWN_TIME && predators.size() < Constants.MAX_PREDATORS) {
            // Only one active poacher at a time
            boolean hasPoacher = predators.stream().anyMatch(p -> p instanceof Poacher);
            if (!hasPoacher) {
                float angle = MathUtils.random(MathUtils.PI2);
                float r     = MathUtils.random(160f, 240f);
                predators.add(new Poacher(
                    player.centerX() + MathUtils.cos(angle) * r,
                    player.centerY() + MathUtils.sin(angle) * r));
            }
        }
    }

    private void handlePredatorScale() {
        if (predatorScaleTimer >= Constants.PREDATOR_SCALE_INTERVAL && predators.size() < Constants.MAX_PREDATORS) {
            predatorScaleTimer = 0;
            float angle = MathUtils.random(MathUtils.PI2);
            float r = MathUtils.random(192f, 320f);
            boolean spawnJaguar = MathUtils.randomBoolean();
            if (spawnJaguar) predators.add(new Jaguar(
                player.centerX() + MathUtils.cos(angle) * r,
                player.centerY() + MathUtils.sin(angle) * r));
            else predators.add(new Eagle(
                player.centerX() + MathUtils.cos(angle) * r,
                player.centerY() + MathUtils.sin(angle) * r));
        }
    }

    // ------------------------------------------------------------------ draw

    private void draw() {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Snap camera to player
        worldCamera.position.set(player.centerX(), player.centerY(), 0);
        worldCamera.update();

        // Apply weather rain tint to clear color
        applyWeatherBackground();

        // ---- World + entities (with night shader) ----
        if (shaderValid) batch.setShader(nightShader);
        batch.setProjectionMatrix(worldCamera.combined);
        batch.begin();
        if (shaderValid) {
            nightShader.setUniformf("u_ambient", ambientRgb[0], ambientRgb[1], ambientRgb[2]);
        }

        renderTiles();
        renderEntities();

        batch.end();
        if (shaderValid) batch.setShader(null);

        // ---- Eagle shadow (no shader, additive) ----
        renderEagleShadows();

        // ---- Lightning overlay ----
        if (lightningFlash > 0.01f) {
            sr.setProjectionMatrix(game.viewport.getCamera().combined);
            sr.begin(ShapeType.Filled);
            sr.setColor(1f, 1f, 0.9f, lightningFlash * 0.5f);
            sr.rect(0, 0, Constants.VIRTUAL_WIDTH, Constants.VIRTUAL_HEIGHT);
            sr.end();
        }

        // ---- HUD (screen-space, no world shader) ----
        batch.setProjectionMatrix(game.viewport.getCamera().combined);
        batch.begin();
        hud.render(batch, player, dayTime, weather, season, score);
        batch.end();

        // ---- Android virtual controls ----
        if (isAndroid) {
            sr.setProjectionMatrix(game.viewport.getCamera().combined);
            sr.begin(ShapeType.Line);
            virtualControls.draw(sr);
            sr.end();
        }
    }

    private void applyWeatherBackground() {
        float r = 0.04f, g = 0.08f, b = 0.03f;
        if (weather == WeatherState.RAIN || weather == WeatherState.STORM) {
            r = 0.04f; g = 0.07f; b = 0.10f;
        } else if (weather == WeatherState.CLOUDY) {
            r = 0.06f; g = 0.10f; b = 0.07f;
        }
        // multiply by ambient brightness
        float br = ambientRgb[0];
        Gdx.gl.glClearColor(r * br, g * br, b * br, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    }

    private void renderTiles() {
        float camLeft   = worldCamera.position.x - worldCamera.viewportWidth  * 0.5f;
        float camBottom = worldCamera.position.y - worldCamera.viewportHeight * 0.5f;
        int ts = Constants.TILE_SIZE;
        int margin = 2;
        int startX = World.worldToTile(camLeft)           - margin;
        int startY = World.worldToTile(camBottom)         - margin;
        int endX   = World.worldToTile(camLeft + worldCamera.viewportWidth)  + margin;
        int endY   = World.worldToTile(camBottom + worldCamera.viewportHeight) + margin;

        for (int ty = startY; ty <= endY; ty++) {
            for (int tx = startX; tx <= endX; tx++) {
                TileType tile = world.getTileAtTile(tx, ty);
                Texture  tex  = game.assets.tiles.get(tile);
                if (tex != null) {
                    batch.draw(tex, tx * ts, ty * ts, ts, ts);
                }
            }
        }
    }

    private void renderEntities() {
        renderList.clear();

        // Gather visible entities
        float cx = player.centerX(), cy = player.centerY();
        float cullRange = 200f;

        for (Insect ins : insects) {
            if (ins.isVisible() && ins.distanceTo(cx, cy) < cullRange) renderList.add(ins);
        }
        for (Colony col : colonies) {
            if (col.isAlive() && col.distanceTo(cx, cy) < cullRange) {
                renderList.add(col);
                for (Insect ins : col.swarm) if (ins.isVisible()) renderList.add(ins);
            }
        }
        for (Predator pred : predators) {
            if (pred.alive && pred.distanceTo(cx, cy) < cullRange) renderList.add(pred);
        }
        renderList.add(player);

        // Sort by Y descending (entities with lower Y drawn last = on top)
        renderList.sort(Comparator.comparingDouble(e -> -e.y));

        for (Entity e : renderList) {
            drawEntity(e);
        }

        // Tongue debug line
        if (player.isTongueActive()) {
            Rectangle tb = player.getTongueBounds();
            batch.end();
            sr.setProjectionMatrix(worldCamera.combined);
            sr.begin(ShapeType.Filled);
            sr.setColor(1f, 0.8f, 0.2f, 0.7f);
            sr.rect(tb.x, tb.y, tb.width, tb.height);
            sr.end();
            batch.begin();
            if (shaderValid) batch.setShader(nightShader);
        }
    }

    private void drawEntity(Entity e) {
        Texture tex = null;
        if (e instanceof Player) {
            tex = ((Player)e).isHurtFlash() ? game.assets.playerHurt : game.assets.player;
        } else if (e instanceof Insect) {
            InsectType t = ((Insect)e).type;
            tex = (t == InsectType.ANT) ? game.assets.ant
                : (t == InsectType.TERMITE) ? game.assets.termite
                : game.assets.beetle;
        } else if (e instanceof Colony) {
            tex = ((Colony)e).type == Colony.Type.ANT_MOUND ? game.assets.antMound : game.assets.termiteHill;
        } else if (e instanceof Jaguar) {
            tex = game.assets.jaguar;
        } else if (e instanceof Eagle) {
            tex = game.assets.eagle;
        } else if (e instanceof Poacher) {
            tex = game.assets.poacher;
            // Draw poacher's net if flying
            Poacher poc = (Poacher)e;
            if (poc.netFlying) {
                batch.draw(game.assets.net, poc.netX - 8, poc.netY - 8, 16, 16);
            }
        }
        if (tex != null) batch.draw(tex, e.x, e.y, e.width, e.height);
    }

    private void renderEagleShadows() {
        boolean any = false;
        for (Predator pred : predators) {
            if (pred instanceof Eagle) {
                Eagle eagle = (Eagle)pred;
                if (eagle.shadowVisible) {
                    if (!any) {
                        batch.setProjectionMatrix(worldCamera.combined);
                        batch.begin();
                        any = true;
                    }
                    batch.draw(game.assets.shadow, eagle.shadowX - 10, eagle.shadowY - 7, 20, 14);
                }
            }
        }
        if (any) batch.end();
    }

    // ---- Called by PauseScreen to show frozen world ----
    public void renderFrozen() {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        batch.setProjectionMatrix(worldCamera.combined);
        batch.begin();
        renderTiles();
        renderEntities();
        batch.end();
    }

    // ------------------------------------------------------------------ death

    private void triggerDeath() {
        gameOver = true;
        game.audio.playDeath();
        game.audio.stopMusic();

        RunStats stats = new RunStats();
        stats.survivalTime   = player.survivalTime;
        stats.insectsEaten   = player.insectsEaten;
        stats.coloniesRaided = player.coloniesRaided;
        stats.causeOfDeath   = player.causeOfDeath();
        stats.score          = score;

        game.setScreen(new DeathScreen(game, stats));
    }

    // ------------------------------------------------------------------ lifecycle

    @Override
    public void resize(int w, int h) {
        game.viewport.update(w, h, true);
        worldViewport.update(w, h, false);
        virtualControls.resize(w, h);
        hud.resize(w, h);
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {
        if (shaderValid) initShader();
    }

    @Override
    public void dispose() {
        super.dispose();
        hud.dispose();
        sr.dispose();
        if (nightShader != null) nightShader.dispose();
    }

    // ------------------------------------------------------------------ helpers

    private void initShader() {
        try {
            String vert = Gdx.files.internal("shaders/night.vert").readString();
            String frag = Gdx.files.internal("shaders/night.frag").readString();
            ShaderProgram.pedantic = false;
            nightShader = new ShaderProgram(vert, frag);
            shaderValid = nightShader.isCompiled();
            if (!shaderValid) Gdx.app.error("Shader", nightShader.getLog());
        } catch (Exception e) {
            shaderValid = false;
            Gdx.app.error("Shader", "Could not load night shader: " + e.getMessage());
        }
    }

    private static float randomWeatherDuration() {
        return MathUtils.random(Constants.WEATHER_MIN_DURATION, Constants.WEATHER_MAX_DURATION);
    }

    private static WeatherState nextWeather(WeatherState current) {
        switch (current) {
            case CLEAR:    return MathUtils.randomBoolean(0.4f) ? WeatherState.CLOUDY : WeatherState.CLEAR;
            case CLOUDY:   return MathUtils.randomBoolean(0.5f) ? WeatherState.RAIN   : WeatherState.CLEAR;
            case RAIN:     return MathUtils.randomBoolean(0.3f) ? WeatherState.STORM  : WeatherState.CLEARING;
            case STORM:    return WeatherState.CLEARING;
            case CLEARING: return WeatherState.CLEAR;
            default:       return WeatherState.CLEAR;
        }
    }

    private static InsectType randomInsectType() {
        float r = MathUtils.random();
        if (r < 0.6f) return InsectType.ANT;
        if (r < 0.9f) return InsectType.TERMITE;
        return InsectType.BEETLE;
    }
}
