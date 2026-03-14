package com.geometrydash.factory;

import com.geometrydash.collectibles.Coin;
import com.geometrydash.collectibles.Collectible;

/**
 * OOP Concept: Factory Design Pattern.
 * CollectibleFactory mirrors ObstacleFactory for collectible items.
 * Adding a new collectible type (e.g. "GEM") only requires a new case here.
 */
public final class CollectibleFactory {

    private CollectibleFactory() {}

    /**
     * Create a Collectible of the specified type.
     *
     * @param type        e.g. "COIN"
     * @param x           world X coordinate
     * @param y           Y offset from ground (negative = above ground)
     * @param scrollSpeed current game scroll speed
     * @return concrete Collectible instance
     */
    public static Collectible create(String type, double x, double y, double scrollSpeed) {
        return switch (type.trim().toUpperCase()) {
            case "COIN" -> new Coin(x, y, scrollSpeed);
            default -> throw new IllegalArgumentException(
                "CollectibleFactory: unknown collectible type '" + type + "'");
        };
    }
}
