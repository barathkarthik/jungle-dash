package com.geometrydash.engine;

import com.geometrydash.audio.SoundManager;
import com.geometrydash.collectibles.Coin;
import com.geometrydash.collectibles.Collectible;
import com.geometrydash.entities.Player;
import com.geometrydash.factory.CollectibleFactory;
import com.geometrydash.factory.ObstacleFactory;
import com.geometrydash.level.Background;
import com.geometrydash.level.Level;
import com.geometrydash.obstacles.Obstacle;
import com.geometrydash.score.ScoreManager;
import com.geometrydash.utils.Constants;
import com.geometrydash.utils.ParticleSystem;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * OOP Concept: Singleton Design Pattern.
 * GameEngine is the single orchestrator of all game logic.
 * Only one instance exists for the application's lifetime.
 *
 * OOP Concept: Encapsulation — all mutable game state (speed, scroll offset,
 * active obstacles, etc.) is private and accessed only through controlled methods.
 *
 * OOP Concept: Abstraction — the tick() method hides the complexity of
 * physics, collision detection, spawning, and rendering behind a single call.
 */
public class GameEngine {

    // ── GameState enum ────────────────────────────────────────────────────────
    /**
     * OOP Concept: Encapsulation of state via enum — prevents illegal state strings.
     */
    public enum GameState { PLAYING, DEAD, WIN, PAUSED }

    // ── Singleton ─────────────────────────────────────────────────────────────
    private static GameEngine instance;

    public static GameEngine getInstance() {
        if (instance == null) instance = new GameEngine();
        return instance;
    }

    // ── Core state ────────────────────────────────────────────────────────────
    private Player       player;
    private Level        currentLevel;
    private Background   background;
    private ParticleSystem particles;
    private BeatMapper   beatMapper;
    private GameLoop     gameLoop;

    private GameState    state;
    private double       scrollOffset;     // total pixels scrolled since level start
    private double       currentSpeed;
    private int          nextObstacleIdx;  // index into level's sorted obstacle list
    private int          nextCoinIdx;
    private InputHandler inputHandler;     // for continuous-jump detection

    private final List<Obstacle>    activeObstacles   = new ArrayList<>();
    private final List<Collectible> activeCollectibles = new ArrayList<>();

    private double       deathPercent;     // % reached at time of death

    // ── Listener for screen transitions ───────────────────────────────────────
    public interface StateListener {
        void onDeath(double percentReached);
        void onWin();
    }
    private StateListener stateListener;

    // ── Constructor (private — Singleton) ────────────────────────────────────
    private GameEngine() {
        particles  = new ParticleSystem();
        background = new Background();
        state      = GameState.DEAD;
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Load a level and prepare everything for play.
     * Called from GameScreen before starting the GameLoop.
     */
    public void loadLevel(Level level, String characterType) {
        this.currentLevel    = level;
        this.player          = new Player(characterType);
        this.scrollOffset    = 0;
        this.currentSpeed    = Constants.BASE_SPEED;
        this.nextObstacleIdx = 0;
        this.nextCoinIdx     = 0;
        this.state           = GameState.PLAYING;
        this.deathPercent    = 0;

        activeObstacles.clear();
        activeCollectibles.clear();
        particles.reset();
        background.reset();

        beatMapper = new BeatMapper(level.getBpm());
        ScoreManager.getInstance().startLevel(level.getName());
        ScoreManager.getInstance().recordAttempt();
        SoundManager.getInstance().startMusic();
    }

    /**
     * Restart the current level after death (increment attempt, keep level).
     */
    public void restart() {
        if (currentLevel == null) return;
        String charType = player != null ? player.getCharacterType() : "CUBE";
        loadLevel(currentLevel, charType);
    }

    /**
     * Master per-frame update.  Called by GameLoop.handle() at ~60 fps.
     * OOP Concept: Abstraction — single call hides all subsystem coordination.
     *
     * @param dt delta-time in seconds (capped at 0.05)
     */
    public void tick(double dt) {
        if (state != GameState.PLAYING) return;

        // 1. Speed ramp — game accelerates over time
        currentSpeed = Math.min(
            Constants.BASE_SPEED + scrollOffset / Constants.SPEED_RAMP,
            Constants.MAX_SPEED
        );
        scrollOffset += currentSpeed * dt;

        // 2. Physics
        PhysicsEngine.applyGravity(player, dt);
        PhysicsEngine.applyMovement(player, dt);
        boolean justLanded = PhysicsEngine.clampToGround(player);
        PhysicsEngine.clampToCeiling(player);

        // Continuous jump: if jump button held and player just touched ground, re-jump
        if (justLanded && inputHandler != null && inputHandler.isJumpHeld()) {
            player.jump();
            getParticles().emitJump(player.getX() + player.getWidth() / 2,
                                    player.getY() + player.getHeight());
        }

        // 3. Player update (rotation, trail)
        player.update(dt);

        // 4. Spawn new obstacles / coins as scroll advances
        spawnUpcoming();

        // 5. Update active obstacles and coins (scroll them left)
        updateActives(dt);

        // 6. Collision detection
        CollisionDetector.checkObstacles(player, activeObstacles).ifPresent(obs -> {
            onDeath();
        });
        int coinsGot = CollisionDetector.checkCollectibles(player, activeCollectibles);
        if (coinsGot > 0) {
            SoundManager.getInstance().playCoin();
            particles.emitCoin(
                player.getX() + player.getWidth() / 2,
                player.getY()
            );
        }

        // 7. Win condition
        if (scrollOffset >= currentLevel.getTotalWidth()) {
            onWin();
            return;
        }

        // 8. Background + BeatMapper + particles
        background.update(dt, currentSpeed);
        beatMapper.update(dt);
        particles.update(dt);
    }

    /**
     * Render the entire game world onto the canvas.
     * Called from GameScreen's AnimationTimer after tick().
     */
    public void render(GraphicsContext gc) {
        // Background (parallax layers + ground)
        background.render(gc);

        // Collectibles below player
        for (Collectible c : activeCollectibles) {
            if (c.isActive()) c.render(gc);
        }

        // Obstacles
        for (Obstacle o : activeObstacles) {
            if (o.isActive()) o.render(gc);
        }

        // Player
        if (state == GameState.PLAYING || state == GameState.DEAD) {
            player.render(gc);
        }

        // Particles (on top of everything)
        particles.render(gc);

        // Pause overlay
        if (state == GameState.PAUSED) renderPauseOverlay(gc);
    }

    // ── Internal helpers ──────────────────────────────────────────────────────

    /** Spawn obstacles and coins whose X position is now within view range. */
    private void spawnUpcoming() {
        double spawnThreshold = scrollOffset + Constants.WINDOW_WIDTH + 200;

        // Spawn obstacles
        List<Level.ObstacleData> obsList = currentLevel.getObstacles();
        while (nextObstacleIdx < obsList.size()) {
            Level.ObstacleData od = obsList.get(nextObstacleIdx);
            if (od.x <= spawnThreshold) {
                // World X → screen X: the obstacle appears at (od.x - scrollOffset)
                double screenX = od.x - scrollOffset + Constants.WINDOW_WIDTH;
                Obstacle obs = ObstacleFactory.create(od.type, screenX, od.y, currentSpeed);
                activeObstacles.add(obs);
                nextObstacleIdx++;
            } else break;
        }

        // Spawn coins
        List<Level.CoinData> coinList = currentLevel.getCoins();
        while (nextCoinIdx < coinList.size()) {
            Level.CoinData cd = coinList.get(nextCoinIdx);
            if (cd.x <= spawnThreshold) {
                double screenX = cd.x - scrollOffset + Constants.WINDOW_WIDTH;
                Collectible coin = CollectibleFactory.create("COIN", screenX, cd.y, currentSpeed);
                activeCollectibles.add(coin);
                nextCoinIdx++;
            } else break;
        }
    }

    /** Update all active obstacles/coins; remove inactive ones. */
    private void updateActives(double dt) {
        // Sync scroll speeds to current game speed
        for (Obstacle o : activeObstacles)    o.setScrollSpeed(currentSpeed);
        for (Collectible c : activeCollectibles) c.setScrollSpeed(currentSpeed);

        Iterator<Obstacle>    oi = activeObstacles.iterator();
        while (oi.hasNext()) { Obstacle o = oi.next(); o.update(dt); if (!o.isActive()) oi.remove(); }

        Iterator<Collectible> ci = activeCollectibles.iterator();
        while (ci.hasNext()) { Collectible c = ci.next(); c.update(dt); if (!c.isActive()) ci.remove(); }
    }

    private void onDeath() {
        if (state != GameState.PLAYING) return;
        state = GameState.DEAD;

        deathPercent = Math.min(100.0, scrollOffset / currentLevel.getTotalWidth() * 100.0);
        ScoreManager.getInstance().recordDeath(deathPercent);
        SoundManager.getInstance().stopMusic();
        SoundManager.getInstance().playDeath();

        // Big particle burst at player position
        particles.emitDeath(
            player.getX() + player.getWidth() / 2,
            player.getY() + player.getHeight() / 2
        );

        if (stateListener != null) stateListener.onDeath(deathPercent);
    }

    private void onWin() {
        if (state != GameState.PLAYING) return;
        state = GameState.WIN;

        ScoreManager.getInstance().recordWin();
        SoundManager.getInstance().stopMusic();
        SoundManager.getInstance().playWin();

        particles.emitWin(Constants.WINDOW_WIDTH / 2, Constants.WINDOW_HEIGHT / 2);

        if (stateListener != null) stateListener.onWin();
    }

    private void renderPauseOverlay(GraphicsContext gc) {
        gc.save();
        gc.setFill(Color.color(0, 0, 0.1, 0.65));
        gc.fillRect(0, 0, Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);
        gc.setFill(Color.web(Constants.COLOR_CYAN));
        gc.setFont(javafx.scene.text.Font.font("Monospace",
                javafx.scene.text.FontWeight.BOLD, 56));
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
        gc.fillText("PAUSED", Constants.WINDOW_WIDTH / 2, Constants.WINDOW_HEIGHT / 2);
        gc.setFont(javafx.scene.text.Font.font("Monospace", 22));
        gc.setFill(Color.web(Constants.COLOR_WHITE));
        gc.fillText("Press ESC to resume", Constants.WINDOW_WIDTH / 2,
                    Constants.WINDOW_HEIGHT / 2 + 50);
        gc.restore();
    }

    // ── Pause toggle ──────────────────────────────────────────────────────────
    public void togglePause() {
        if (state == GameState.PLAYING) {
            state = GameState.PAUSED;
            SoundManager.getInstance().stopMusic();
        } else if (state == GameState.PAUSED) {
            state = GameState.PLAYING;
            SoundManager.getInstance().startMusic();
        }
    }

    // ── Getters ───────────────────────────────────────────────────────────────
    public GameState      getState()          { return state; }
    public Player         getPlayer()         { return player; }
    public Level          getCurrentLevel()   { return currentLevel; }
    public double         getScrollOffset()   { return scrollOffset; }
    public double         getCurrentSpeed()   { return currentSpeed; }
    public BeatMapper     getBeatMapper()     { return beatMapper; }
    public ParticleSystem getParticles()      { return particles; }
    public double         getDeathPercent()   { return deathPercent; }
    public double getProgressPercent() {
        if (currentLevel == null) return 0;
        return Math.min(100.0, scrollOffset / currentLevel.getTotalWidth() * 100.0);
    }

    public void setStateListener(StateListener l)   { this.stateListener = l; }
    public void setInputHandler(InputHandler ih)    { this.inputHandler  = ih; }

    /** Provide the game loop reference (set from GameScreen). */
    public void setGameLoop(GameLoop loop) { this.gameLoop = loop; }
    public GameLoop getGameLoop()          { return gameLoop; }
}
