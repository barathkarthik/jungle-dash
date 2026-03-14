package com.geometrydash.level;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * OOP Concept: Single Responsibility Principle + Encapsulation.
 * LevelLoader has exactly one job: parse a text level file into a Level object.
 * It knows nothing about rendering, physics, or game state.
 *
 * Level file format:
 *   NAME=Void Passage
 *   BPM=120
 *   SONG=assets/audio/bgmusic.wav
 *   LENGTH=6000
 *
 *   # BEAT,TYPE,X,Y
 *   1,SPIKE,700,0
 *   4,COIN,900,-70
 *   5,FLYING,1100,-90
 */
public final class LevelLoader {

    private LevelLoader() {}

    /**
     * Load a Level from a text file.
     *
     * @param filePath path to the level .txt file (relative to working directory)
     * @return fully populated Level object
     * @throws IOException if the file cannot be read
     */
    public static Level load(String filePath) throws IOException {
        String name       = filePath;
        double bpm        = 120.0;
        String songPath   = "assets/audio/bgmusic.wav";
        double totalWidth = 6000.0;

        List<Level.ObstacleData> obstacles = new ArrayList<>();
        List<Level.CoinData>     coins     = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                // ── Header fields ─────────────────────────────────────────────
                if (line.startsWith("NAME=")) {
                    name = line.substring(5).trim();
                    continue;
                }
                if (line.startsWith("BPM=")) {
                    bpm = parseDouble(line.substring(4));
                    continue;
                }
                if (line.startsWith("SONG=")) {
                    songPath = line.substring(5).trim();
                    continue;
                }
                if (line.startsWith("LENGTH=")) {
                    totalWidth = parseDouble(line.substring(7));
                    continue;
                }

                // ── Data rows: BEAT,TYPE,X,Y  (BEAT is decorative; we use X,Y) ──
                String[] parts = line.split(",");
                if (parts.length < 4) continue;

                // parts[0] = BEAT (we parse but don't use — kept for BeatMapper future use)
                String type = parts[1].trim().toUpperCase();
                double x    = parseDouble(parts[2]);
                double y    = parseDouble(parts[3]);

                if (type.equals("COIN")) {
                    coins.add(new Level.CoinData(x, y));
                } else {
                    obstacles.add(new Level.ObstacleData(type, x, y));
                }
            }
        }

        return new Level(name, bpm, songPath, totalWidth, obstacles, coins);
    }

    private static double parseDouble(String s) {
        try {
            return Double.parseDouble(s.trim());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}
