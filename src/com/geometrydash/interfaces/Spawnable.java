package com.geometrydash.interfaces;

/**
 * OOP Concept: Abstraction via Interface — the Factory pattern contract.
 * Obstacles and Collectibles implement Spawnable so that LevelLoader can
 * hand raw data (x, y, type) to the factory classes without knowing which
 * concrete class will be produced.  This decouples the parsing logic from
 * the instantiation logic — a core dependency-inversion principle.
 */
public interface Spawnable {

    /**
     * @return the world X coordinate where this object should be spawned
     */
    double getSpawnX();

    /**
     * @return the world Y coordinate where this object should be spawned
     *         (0 means at ground level; negative values mean above ground)
     */
    double getSpawnY();

    /**
     * @return a string key identifying the type (e.g. "SPIKE", "COIN")
     *         used by factories to reconstruct this object if needed
     */
    String getType();
}
