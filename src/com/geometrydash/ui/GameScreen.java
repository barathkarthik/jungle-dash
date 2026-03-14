package com.geometrydash.ui;

import com.geometrydash.engine.*;
import com.geometrydash.level.Level;
import com.geometrydash.level.LevelLoader;
import com.geometrydash.utils.Constants;
import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

import java.io.IOException;

/**
 * OOP Concept: Encapsulation — GameScreen owns the Canvas, AnimationTimer,
 * HUD, DeathScreen, and WinScreen.  It delegates all game-logic to GameEngine.
 *
 * This is the primary gameplay view.  It:
 *  1. Loads the level via LevelLoader
 *  2. Loads the GameEngine and starts the GameLoop
 *  3. Renders the world + HUD + overlay screens each frame
 *  4. Handles RETRY / MENU / WIN navigation via callbacks
 */
public class GameScreen {

    private final Canvas         canvas;
    private final GraphicsContext gc;
    private final GameEngine     engine;
    private final HUD            hud;
    private final DeathScreen    deathScreen;
    private final WinScreen      winScreen;
    private final InputHandler   inputHandler;
    private final GameLoop       gameLoop;
    private final Scene          scene;

    // ── Callback ──────────────────────────────────────────────────────────────
    public interface NavigationListener {
        void goToMenu();
    }
    private NavigationListener navListener;

    private double totalTime = 0;

    // ── Constructor ───────────────────────────────────────────────────────────
    public GameScreen(Scene scene, String levelFile, String characterType) {
        this.scene = scene;

        // Canvas setup
        canvas = new Canvas(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);
        gc     = canvas.getGraphicsContext2D();

        // Engine
        engine = GameEngine.getInstance();

        // Load level
        Level level = null;
        try {
            level = LevelLoader.load(levelFile);
        } catch (IOException e) {
            System.err.println("[GameScreen] Could not load level '" + levelFile + "': " + e.getMessage());
            // Create a minimal empty level so the game still starts
            level = new Level("EMPTY", 120, "", 4000,
                    new java.util.ArrayList<>(), new java.util.ArrayList<>());
        }
        engine.loadLevel(level, characterType);

        // HUD
        hud = new HUD();
        engine.getBeatMapper().addListener(hud::onBeat);

        // Overlays
        deathScreen = new DeathScreen();
        winScreen   = new WinScreen();

        // Engine state listener
        engine.setStateListener(new GameEngine.StateListener() {
            @Override
            public void onDeath(double percent) {
                deathScreen.show(percent);
                winScreen.hide();
            }
            @Override
            public void onWin() {
                winScreen.show();
                deathScreen.hide();
            }
        });

        // Input
        inputHandler = new InputHandler(scene, engine.getPlayer(), engine, engine.getParticles());
        engine.setInputHandler(inputHandler);

        // Game loop (AnimationTimer subclass)
        gameLoop = new GameLoop(engine);
        engine.setGameLoop(gameLoop);

        // Mouse: overlay buttons take priority; otherwise forward jump to InputHandler
        scene.setOnMousePressed(e -> handleMousePress(e));
        scene.setOnMouseReleased(e -> inputHandler.setJumpHeld(false));

        // Key input already handled by InputHandler;
        // we attach additional key handling for overlay buttons via mouse only
    }

    /** Return the canvas (caller adds it to the scene graph). */
    public Canvas getCanvas() { return canvas; }

    /** Start the game loop. */
    public void start() { gameLoop.start(); }

    /** Stop the game loop (called when navigating away). */
    public void stop() { gameLoop.stop(); }

    public void setNavigationListener(NavigationListener l) { this.navListener = l; }

    // ── Per-frame render (called from the AnimationTimer indirectly) ──────────
    /**
     * Called every frame by a separate AnimationTimer in GameWindow
     * that runs alongside the GameLoop so rendering is decoupled from logic.
     *
     * OOP Concept: Polymorphism — engine.render(gc) calls render on every
     * active GameObject via the Renderable interface, without knowing types.
     */
    public void renderFrame(double dt) {
        totalTime += dt;

        // Clear
        gc.setFill(Color.web(Constants.COLOR_BG));
        gc.fillRect(0, 0, Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);

        // World + entities + particles
        engine.render(gc);

        // HUD (always on top of world)
        hud.update(dt);
        hud.render(gc);

        // Overlay screens
        deathScreen.update(dt);
        deathScreen.render(gc);

        winScreen.update(dt);
        winScreen.render(gc);
    }

    // ── Mouse input ───────────────────────────────────────────────────────────
    private void handleMousePress(MouseEvent e) {
        double mx = e.getX(), my = e.getY();

        // Death screen buttons
        if (deathScreen.isVisible()) {
            if (deathScreen.isRetryClicked(mx, my)) {
                deathScreen.hide();
                engine.restart();
                return;
            }
            if (deathScreen.isMenuClicked(mx, my)) {
                stop();
                if (navListener != null) navListener.goToMenu();
                return;
            }
            return; // block jump while death screen is up
        }

        // Win screen buttons
        if (winScreen.isVisible()) {
            if (winScreen.isPlayAgainClicked(mx, my)) {
                winScreen.hide();
                engine.restart();
                return;
            }
            if (winScreen.isMenuClicked(mx, my)) {
                stop();
                if (navListener != null) navListener.goToMenu();
                return;
            }
            return;
        }

        // No overlay active — forward click to InputHandler as a jump
        inputHandler.setJumpHeld(true);
        inputHandler.handleJump();
    }
}
