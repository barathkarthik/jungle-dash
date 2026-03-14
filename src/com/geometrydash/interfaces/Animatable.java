package com.geometrydash.interfaces;

/**
 * OOP Concept: Abstraction via Interface.
 * Animatable separates the concern of "time-based state change" from rendering.
 * Anything that needs to update its state each game frame implements this.
 * Using an interface (not an abstract class) allows a class to be both
 * Animatable AND Renderable — Java's multiple interface inheritance at work.
 */
public interface Animatable {

    /**
     * Advance the object's state by deltaTime seconds.
     * Called once per frame from the game loop.
     *
     * @param dt elapsed time since last frame in seconds (capped at ~0.05s)
     */
    void update(double dt);

    /**
     * Reset this object to its initial state.
     * Used when restarting a level after death.
     */
    void reset();
}
