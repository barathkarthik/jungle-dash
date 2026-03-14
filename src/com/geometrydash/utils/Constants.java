package com.geometrydash.utils;

/**
 * OOP Concept: Encapsulation — all magic numbers live in one place.
 * Constants are public static final so they are globally accessible
 * without instantiation, acting as a configuration contract for the system.
 */
public final class Constants {

    // Prevent instantiation of this utility class
    private Constants() {}

    // ── Window ───────────────────────────────────────────────────────────────
    public static final double WINDOW_WIDTH  = 1280.0;
    public static final double WINDOW_HEIGHT = 720.0;
    public static final String WINDOW_TITLE  = "JUNGLE DASH";

    // ── World ────────────────────────────────────────────────────────────────
    /** Y-coordinate of the top surface of the ground platform */
    public static final double GROUND_Y       = 580.0;
    /** Height of the visible ground strip drawn below GROUND_Y */
    public static final double GROUND_HEIGHT  = 140.0;
    /** Topmost Y the player can reach (ceiling death line) */
    public static final double CEILING_Y      = 20.0;

    // ── Player ───────────────────────────────────────────────────────────────
    /** Fixed horizontal screen position of the player */
    public static final double PLAYER_X    = 200.0;
    /** Initial Y when standing on ground */
    public static final double PLAYER_Y    = GROUND_Y - 40.0;
    public static final double PLAYER_SIZE = 40.0;
    /** Maximum jumps allowed (3 = normal + double + triple) */
    public static final int    MAX_JUMPS   = 3;

    // ── Physics ──────────────────────────────────────────────────────────────
    /** Downward acceleration in px/s² */
    public static final double GRAVITY       = 1800.0;
    /** Initial upward velocity on jump (negative = up) */
    public static final double JUMP_VELOCITY = -720.0;
    /** Rotation speed in degrees/s while airborne */
    public static final double ROTATION_SPEED = 360.0;

    // ── Gameplay speed ───────────────────────────────────────────────────────
    /** Starting scroll speed in px/s */
    public static final double BASE_SPEED  = 320.0;
    /** px of scroll before speed increases by 1 unit */
    public static final double SPEED_RAMP  = 250.0;
    /** Max speed cap */
    public static final double MAX_SPEED   = 600.0;

    // ── Colour Palette (JUNGLE FOREST) ───────────────────────────────────────
    /** Background — deep forest dark */
    public static final String COLOR_BG       = "#0A1F0A";
    /** Neon leaf green — player, progress bar, HUD accents */
    public static final String COLOR_CYAN     = "#39FF14";
    /** Fiery orange-red — obstacles, danger indicators */
    public static final String COLOR_MAGENTA  = "#FF4500";
    /** Golden yellow — coins */
    public static final String COLOR_YELLOW   = "#FFD700";
    /** Soft nature white for text */
    public static final String COLOR_WHITE    = "#F0FFE8";
    /** Dark forest for grid/panel */
    public static final String COLOR_GRID     = "#1A3A1A";
    /** Dark forest panel for overlays */
    public static final String COLOR_OVERLAY  = "rgba(5,20,5,0.88)";

    // ── UI Geometry ──────────────────────────────────────────────────────────
    public static final double HUD_HEIGHT       = 60.0;
    public static final double PROGRESS_BAR_W   = 400.0;
    public static final double PROGRESS_BAR_H   = 12.0;
    public static final int    BEAT_BAR_COUNT   = 8;
    public static final double BEAT_BAR_W       = 6.0;
    public static final double BEAT_BAR_MAX_H   = 40.0;

    // ── Particles ────────────────────────────────────────────────────────────
    public static final int    DEATH_PARTICLE_COUNT = 32;
    public static final int    JUMP_PARTICLE_COUNT  = 6;
    public static final int    COIN_PARTICLE_COUNT  = 10;
    public static final double PARTICLE_LIFE_DEATH  = 0.6;
    public static final double PARTICLE_LIFE_JUMP   = 0.25;
    public static final double PARTICLE_LIFE_COIN   = 0.4;

    // ── Paths ────────────────────────────────────────────────────────────────
    public static final String SCORES_FILE   = "data/scores.txt";
    public static final String LEVELS_DIR    = "assets/levels/";
    public static final String AUDIO_DIR     = "assets/audio/";
    public static final String LEVEL_EASY    = LEVELS_DIR + "level1.txt";
    public static final String LEVEL_MEDIUM  = LEVELS_DIR + "level2.txt";
    public static final String LEVEL_HARD    = LEVELS_DIR + "level3.txt";
}
