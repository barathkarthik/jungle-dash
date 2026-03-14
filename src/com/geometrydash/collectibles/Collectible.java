package com.geometrydash.collectibles;

import com.geometrydash.entities.GameObject;
import com.geometrydash.interfaces.Spawnable;

/**
 * OOP Concept: Inheritance + Abstraction.
 * Collectible is the mid-tier abstract class for all pickup items:
 *   GameObject → Collectible → Coin
 *
 * Provides shared scrolling behaviour (collectibles move with the world),
 * while forcing each subclass to define collect() — its reward effect.
 */
public abstract class Collectible extends GameObject implements Spawnable {

    protected final double spawnX;
    protected final double spawnY;
    protected double scrollSpeed;
    protected boolean collected;

    protected Collectible(double x, double y, double size, double scrollSpeed) {
        super(x, y, size, size);
        this.spawnX      = x;
        this.spawnY      = y;
        this.scrollSpeed = scrollSpeed;
        this.collected   = false;
    }

    /**
     * Scroll left; deactivate when off-screen OR when collected.
     * OOP Concept: Template Method — shared scrolling behaviour.
     */
    @Override
    public void update(double dt) {
        x -= scrollSpeed * dt;
        if (x + width < -100 || collected) {
            active = false;
        }
    }

    /**
     * Called when the player overlaps this collectible.
     * Each subclass defines its own reward logic.
     * OOP Concept: Polymorphism — the engine calls collect() without knowing the type.
     */
    public abstract void collect();

    public boolean isCollected() { return collected; }

    public void setScrollSpeed(double speed) { this.scrollSpeed = speed; }

    // ── Spawnable ──────────────────────────────────────────────────────────────
    @Override public double getSpawnX() { return spawnX; }
    @Override public double getSpawnY() { return spawnY; }
}
