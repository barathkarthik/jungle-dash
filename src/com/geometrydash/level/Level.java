package com.geometrydash.level;

import java.util.ArrayList;
import java.util.List;

/**
 * OOP Concept: Encapsulation — Level is a pure data-holder (POJO).
 * It separates the representation of level data from the logic that
 * loads it (LevelLoader) and the logic that runs it (GameEngine).
 *
 * Contains nested record-like data classes for obstacle and coin spawn data.
 */
public class Level {

    // ── Nested data records ───────────────────────────────────────────────────

    /**
     * Raw spawn descriptor for an obstacle, as parsed from the level file.
     * OOP Concept: Encapsulation — groups related fields into one coherent unit.
     */
    public static class ObstacleData {
        public final String type;
        public final double x;
        public final double y;   // y-offset from ground (0 = ground level)

        public ObstacleData(String type, double x, double y) {
            this.type = type;
            this.x    = x;
            this.y    = y;
        }
    }

    /**
     * Raw spawn descriptor for a collectible.
     */
    public static class CoinData {
        public final double x;
        public final double y;   // y-offset from ground (negative = above ground)

        public CoinData(double x, double y) {
            this.x = x;
            this.y = y;
        }
    }

    // ── Level metadata ────────────────────────────────────────────────────────
    private final String name;
    private final double bpm;
    private final String songPath;
    private final double totalWidth;     // in pixels — defines the win condition

    // ── Spawn lists ───────────────────────────────────────────────────────────
    private final List<ObstacleData> obstacles;
    private final List<CoinData>     coins;

    // ── Constructor ───────────────────────────────────────────────────────────
    public Level(String name, double bpm, String songPath, double totalWidth,
                 List<ObstacleData> obstacles, List<CoinData> coins) {
        this.name       = name;
        this.bpm        = bpm;
        this.songPath   = songPath;
        this.totalWidth = totalWidth;
        this.obstacles  = new ArrayList<>(obstacles);
        this.coins      = new ArrayList<>(coins);
    }

    // ── Getters ───────────────────────────────────────────────────────────────
    public String             getName()       { return name;      }
    public double             getBpm()        { return bpm;       }
    public String             getSongPath()   { return songPath;  }
    public double             getTotalWidth() { return totalWidth;}
    public List<ObstacleData> getObstacles()  { return obstacles; }
    public List<CoinData>     getCoins()      { return coins;     }

    @Override
    public String toString() {
        return "Level[" + name + ", bpm=" + bpm + ", width=" + totalWidth
               + ", obstacles=" + obstacles.size() + ", coins=" + coins.size() + "]";
    }
}
