package com.geometrydash.factory;

import com.geometrydash.obstacles.*;

/**
 * OOP Concept: Factory Design Pattern.
 * ObstacleFactory decouples the creation of Obstacle objects from the code
 * that uses them.  LevelLoader provides (type, x, y, speed) and the factory
 * decides WHICH concrete class to instantiate.
 *
 * Benefits demonstrated:
 *  - Open/Closed Principle: add new obstacle types by adding a case here,
 *    with no changes to LevelLoader or GameEngine.
 *  - Polymorphism: the factory always returns the abstract type Obstacle,
 *    so callers never depend on concrete classes.
 */
public final class ObstacleFactory {

    // Prevent instantiation — this is a pure static factory
    private ObstacleFactory() {}

    /**
     * Create an Obstacle of the specified type.
     *
     * @param type        one of "SPIKE", "SPIKE_CEIL", "FLYING", "BLOCK"
     * @param x           world X coordinate
     * @param y           world Y offset (used by FLYING; ignored by others)
     * @param scrollSpeed current game scroll speed
     * @return concrete Obstacle instance typed as the abstract Obstacle
     * @throws IllegalArgumentException if type is not recognised
     */
    public static Obstacle create(String type, double x, double y, double scrollSpeed) {
        return switch (type.trim().toUpperCase()) {
            case "SPIKE"      -> new Spike(x, scrollSpeed, false);
            case "SPIKE_CEIL" -> new Spike(x, scrollSpeed, true);
            case "FLYING"     -> new FlyingObstacle(x, y, scrollSpeed);
            case "BLOCK"      -> new Block(x, scrollSpeed);
            case "BLOCK_TALL" -> new Block(x, scrollSpeed, 80.0);
            default -> throw new IllegalArgumentException(
                "ObstacleFactory: unknown obstacle type '" + type + "'");
        };
    }
}
