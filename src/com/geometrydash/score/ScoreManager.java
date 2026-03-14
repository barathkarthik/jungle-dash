package com.geometrydash.score;

import java.util.HashMap;
import java.util.Map;

/**
 * OOP Concept: Singleton Design Pattern.
 * Only one ScoreManager exists for the entire application lifetime.
 * It acts as the single source of truth for all scoring data.
 *
 * OOP Concept: Encapsulation — LevelScore is a nested static class whose
 * fields are package-private, accessible only within the score package.
 *
 * Delegates file persistence to FileScoreStorage (separation of concerns).
 */
public class ScoreManager {

    // ── Singleton ─────────────────────────────────────────────────────────────
    private static ScoreManager instance;

    public static ScoreManager getInstance() {
        if (instance == null) {
            instance = new ScoreManager();
        }
        return instance;
    }

    // ── Nested data class (Encapsulation) ─────────────────────────────────────
    /**
     * Holds all persistent data for a single level.
     * Made static so FileScoreStorage can reference it without a ScoreManager instance.
     */
    public static class LevelScore {
        public double bestPercent = 0.0;
        public int    attempts    = 0;
        public int    coins       = 0;
    }

    // ── State ─────────────────────────────────────────────────────────────────
    private final Map<String, LevelScore> scores;
    private final FileScoreStorage        storage;

    /** Current session state — reset on each level start */
    private String  currentLevel;
    private int     sessionCoins;

    private ScoreManager() {
        storage = new FileScoreStorage();
        scores  = storage.load();
    }

    // ── Session management ────────────────────────────────────────────────────

    /** Call when a level begins. */
    public void startLevel(String levelName) {
        this.currentLevel = levelName;
        this.sessionCoins = 0;
        scores.computeIfAbsent(levelName, k -> new LevelScore());
    }

    /** Increment attempt count. */
    public void recordAttempt() {
        if (currentLevel == null) return;
        scores.get(currentLevel).attempts++;
        storage.save(scores);
    }

    /** Called when the player dies. Updates best percent if improved. */
    public void recordDeath(double reachedPercent) {
        if (currentLevel == null) return;
        LevelScore s = scores.get(currentLevel);
        if (reachedPercent > s.bestPercent) {
            s.bestPercent = reachedPercent;
        }
        storage.save(scores);
    }

    /** Called when the player wins. */
    public void recordWin() {
        if (currentLevel == null) return;
        LevelScore s = scores.get(currentLevel);
        s.bestPercent = 100.0;
        s.coins       = Math.max(s.coins, sessionCoins);
        storage.save(scores);
    }

    /** Add a coin collected this session. */
    public void addCoin() {
        sessionCoins++;
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    public double getBestPercent(String levelName) {
        LevelScore s = scores.get(levelName);
        return (s == null) ? 0.0 : s.bestPercent;
    }

    public int getAttempts(String levelName) {
        LevelScore s = scores.get(levelName);
        return (s == null) ? 0 : s.attempts;
    }

    public int getBestCoins(String levelName) {
        LevelScore s = scores.get(levelName);
        return (s == null) ? 0 : s.coins;
    }

    public int getSessionCoins() { return sessionCoins; }

    public int getCurrentAttempts() {
        if (currentLevel == null) return 0;
        LevelScore s = scores.get(currentLevel);
        return (s == null) ? 0 : s.attempts;
    }
}
