package com.geometrydash.engine;

import com.geometrydash.entities.Player;
import com.geometrydash.utils.Constants;

/**
 * OOP Concept: Encapsulation + Single Responsibility Principle.
 * All physics calculations are isolated here so that Player doesn't need
 * to know gravity constants, and GameEngine doesn't repeat physics logic.
 *
 * This is a static utility class — no state, no instantiation needed.
 * It operates directly on the Player object (Strategy-like behaviour).
 */
public final class PhysicsEngine {

    private PhysicsEngine() {}

    /**
     * Apply gravity to the player's vertical velocity.
     * Called once per frame BEFORE applyMovement.
     *
     * @param player the player to update
     * @param dt     delta-time in seconds
     */
    public static void applyGravity(Player player, double dt) {
        // v = v₀ + a·t
        player.setVelocityY(player.getVelocityY() + Constants.GRAVITY * dt);
    }

    /**
     * Move the player vertically based on current velocity.
     * Called after applyGravity each frame.
     *
     * @param player the player to update
     * @param dt     delta-time in seconds
     */
    public static void applyMovement(Player player, double dt) {
        // y = y₀ + v·t
        player.setY(player.getY() + player.getVelocityY() * dt);
    }

    /**
     * Clamp the player to the ground surface.
     * Calls player.land() which resets jump count and snaps rotation.
     *
     * @param player the player to clamp
     * @return true if the player just landed this frame
     */
    public static boolean clampToGround(Player player) {
        double groundTop = Constants.GROUND_Y - Constants.PLAYER_SIZE;
        if (player.getY() >= groundTop) {
            player.setY(groundTop);
            if (!player.isOnGround()) {
                player.land();    // triggers snap + jump reset
                return true;      // landed this frame
            }
            player.setOnGround(true);
        }
        return false;
    }

    /**
     * If the player somehow reaches the absolute ceiling, kill their upward velocity.
     * (Actual death from ceiling spikes is handled by CollisionDetector.)
     *
     * @param player the player to clamp
     */
    public static void clampToCeiling(Player player) {
        if (player.getY() < Constants.CEILING_Y) {
            player.setY(Constants.CEILING_Y);
            player.setVelocityY(Math.max(0, player.getVelocityY()));
        }
    }
}
