package com.geometrydash.obstacles;

import com.geometrydash.entities.GameObject;
import com.geometrydash.interfaces.Spawnable;

/**
 * OOP Concept: Inheritance + Abstraction.
 * Obstacle is the mid-tier abstract class in the hierarchy:
 *   GameObject → Obstacle → Spike / FlyingObstacle / Block
 *
 * All obstacles share scrolling behaviour (they move left as the world scrolls).
 * The concrete render() varies per subclass — this is Polymorphism in action.
 */
public abstract class Obstacle extends GameObject implements Spawnable {

    /** World-space X position where this obstacle was spawned */
    protected final double spawnX;
    /** World-space Y offset from ground (negative = above ground) */
    protected final double spawnY;
    /** Current horizontal scroll speed (mirrors game speed) */
    protected double scrollSpeed;

    protected Obstacle(double x, double y, double width, double height, double scrollSpeed) {
        super(x, y, width, height);
        this.spawnX      = x;
        this.spawnY      = y;
        this.scrollSpeed = scrollSpeed;
    }

    /**
     * Scroll the obstacle to the left each frame.
     * Deactivate when off the left edge of the screen.
     * OOP Concept: Template Method — shared logic lives here; render() is abstract.
     */
    @Override
    public void update(double dt) {
        x -= scrollSpeed * dt;
        if (x + width < -100) {
            active = false;   // signal the engine to remove this obstacle
        }
    }

    /** Update the scroll speed to match the game's current speed. */
    public void setScrollSpeed(double speed) {
        this.scrollSpeed = speed;
    }

    public double getScrollSpeed() { return scrollSpeed; }

    // ── Spawnable ──────────────────────────────────────────────────────────────
    @Override public double getSpawnX() { return spawnX; }
    @Override public double getSpawnY() { return spawnY; }
}
