package com.geometrydash.engine;

import com.geometrydash.collectibles.Collectible;
import com.geometrydash.entities.Player;
import com.geometrydash.obstacles.Obstacle;

import java.util.List;
import java.util.Optional;

/**
 * OOP Concept: Encapsulation — all collision-related queries live here.
 * OOP Concept: Polymorphism — uses the Collidable interface's isCollidingWith()
 *              default method, so no concrete-type checks are needed.
 *
 * Performs AABB (Axis-Aligned Bounding Box) collision tests between
 * the player and lists of obstacles / collectibles.
 */
public final class CollisionDetector {

    private CollisionDetector() {}

    /**
     * Check if the player is colliding with any obstacle.
     * Returns the FIRST obstacle hit, wrapped in Optional.
     *
     * OOP Concept: Polymorphism — each Obstacle's getBounds() may be overridden
     * (e.g. Spike returns a tighter triangle-fitting box), but this code
     * only knows "Collidable" — it doesn't care which subtype it is.
     *
     * @param player    the player
     * @param obstacles the active obstacle list
     * @return Optional containing the first colliding Obstacle, or empty
     */
    public static Optional<Obstacle> checkObstacles(Player player,
                                                     List<Obstacle> obstacles) {
        for (Obstacle obs : obstacles) {
            if (!obs.isActive()) continue;
            // isCollidingWith() is the Collidable default interface method (AABB)
            if (player.isCollidingWith(obs)) {
                return Optional.of(obs);
            }
        }
        return Optional.empty();
    }

    /**
     * Check all collectibles against the player.
     * Any overlapping, uncollected collectible is collected immediately.
     *
     * @param player       the player
     * @param collectibles the active collectible list
     * @return number of collectibles collected this frame
     */
    public static int checkCollectibles(Player player,
                                        List<? extends Collectible> collectibles) {
        int collected = 0;
        for (Collectible c : collectibles) {
            if (!c.isActive() || c.isCollected()) continue;
            if (player.isCollidingWith(c)) {
                c.collect();
                collected++;
            }
        }
        return collected;
    }
}
