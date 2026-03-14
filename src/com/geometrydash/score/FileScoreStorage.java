package com.geometrydash.score;

import com.geometrydash.utils.Constants;

import java.io.*;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;

/**
 * OOP Concept: Encapsulation — file I/O is isolated here; ScoreManager
 *              never touches file paths or parsing directly.
 * OOP Concept: Single Responsibility Principle — this class does ONE thing:
 *              persist and retrieve score records from disk.
 *
 * File format (one level per line):
 *   LEVEL_NAME|bestPercent|attempts|coins
 *   e.g.  EASY|73.5|12|3
 */
public class FileScoreStorage {

    private final String filePath;

    public FileScoreStorage() {
        this.filePath = Constants.SCORES_FILE;
        ensureFileExists();
    }

    /** Create data/scores.txt (and parent dirs) if they don't exist. */
    private void ensureFileExists() {
        try {
            Path p = Paths.get(filePath);
            Files.createDirectories(p.getParent());
            if (!Files.exists(p)) {
                Files.createFile(p);
            }
        } catch (IOException e) {
            System.err.println("[FileScoreStorage] Could not create scores file: " + e.getMessage());
        }
    }

    /**
     * Persist all level scores to disk.
     * @param scores map of levelName → LevelScore
     */
    public void save(Map<String, ScoreManager.LevelScore> scores) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            for (Map.Entry<String, ScoreManager.LevelScore> entry : scores.entrySet()) {
                ScoreManager.LevelScore s = entry.getValue();
                bw.write(entry.getKey() + "|"
                        + String.format("%.1f", s.bestPercent) + "|"
                        + s.attempts + "|"
                        + s.coins);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("[FileScoreStorage] Save error: " + e.getMessage());
        }
    }

    /**
     * Load all score records from disk.
     * @return map of levelName → LevelScore; empty map on any error
     */
    public Map<String, ScoreManager.LevelScore> load() {
        Map<String, ScoreManager.LevelScore> map = new HashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("\\|");
                if (parts.length < 4) continue;
                String name       = parts[0].trim();
                double bestPct    = Double.parseDouble(parts[1].trim());
                int    attempts   = Integer.parseInt(parts[2].trim());
                int    coins      = Integer.parseInt(parts[3].trim());
                ScoreManager.LevelScore s = new ScoreManager.LevelScore();
                s.bestPercent = bestPct;
                s.attempts    = attempts;
                s.coins       = coins;
                map.put(name, s);
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("[FileScoreStorage] Load error: " + e.getMessage());
        }
        return map;
    }
}
