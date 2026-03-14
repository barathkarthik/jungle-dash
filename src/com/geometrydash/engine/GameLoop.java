package com.geometrydash.engine;

import javafx.animation.AnimationTimer;

/**
 * OOP Concept: Inheritance — extends JavaFX AnimationTimer.
 * OOP Concept: Encapsulation — delta-time computation is hidden inside here.
 *
 * GameLoop is the heartbeat of the game.  JavaFX calls handle() on every
 * vsync pulse (~60 times/second).  We compute a capped delta-time and
 * hand it to GameEngine.tick() so all game logic advances correctly.
 *
 * Why cap dt at 0.05s?  If the window is minimised or the system lags,
 * a huge dt would teleport the player through obstacles.  Capping prevents that.
 */
public class GameLoop extends AnimationTimer {

    /** Maximum allowed dt in seconds (~20 fps floor). */
    private static final double MAX_DT = 0.05;

    private final GameEngine engine;
    private long lastNanoTime;
    private boolean started;

    public GameLoop(GameEngine engine) {
        this.engine  = engine;
        this.started = false;
    }

    @Override
    public void start() {
        lastNanoTime = System.nanoTime();
        started      = true;
        super.start();
    }

    /**
     * Called by JavaFX once per frame at display refresh rate.
     * OOP Concept: Polymorphism — overrides AnimationTimer.handle().
     *
     * @param now current time in nanoseconds
     */
    @Override
    public void handle(long now) {
        if (!started) {
            lastNanoTime = now;
            started      = true;
            return;
        }

        // Convert nanoseconds to seconds and cap
        double dt = (now - lastNanoTime) / 1_000_000_000.0;
        dt = Math.min(dt, MAX_DT);
        lastNanoTime = now;

        engine.tick(dt);
    }
}
