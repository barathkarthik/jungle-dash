package com.geometrydash.ui;

import com.geometrydash.engine.BeatMapper;
import com.geometrydash.engine.GameEngine;
import com.geometrydash.interfaces.Animatable;
import com.geometrydash.interfaces.Renderable;
import com.geometrydash.score.ScoreManager;
import com.geometrydash.utils.Constants;
import com.geometrydash.utils.AnimationFrame;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * OOP Concept: Encapsulation + Abstraction via Renderable/Animatable.
 * HUD draws the in-game heads-up display on top of the world each frame.
 * It reads state from GameEngine (read-only) and renders to the canvas.
 *
 * Components:
 *  - Top-left:   ATTEMPT #N
 *  - Top-centre: Progress bar (0–100 %) with neon fill
 *  - Top-right:  Coin counter
 *  - Bottom:     8-bar beat visualiser that pulses with the BPM
 */
public class HUD implements Renderable, Animatable {

    private static final double W = Constants.WINDOW_WIDTH;

    // Beat visualiser state
    private final double[] barHeights = new double[Constants.BEAT_BAR_COUNT];
    private double totalTime;

    // Fonts (lazy-initialised once)
    private Font fontSmall;
    private Font fontMed;

    public HUD() {
        fontSmall = Font.font("Monospace", FontWeight.BOLD, 15);
        fontMed   = Font.font("Monospace", FontWeight.BOLD, 20);

        // Register beat listener on BeatMapper
        // (BeatMapper is retrieved from engine each render — set up lazily)
    }

    // ── Animatable ────────────────────────────────────────────────────────────
    @Override
    public void update(double dt) {
        totalTime += dt;

        // Decay all bars
        for (int i = 0; i < barHeights.length; i++) {
            barHeights[i] = Math.max(0, barHeights[i] - dt * 90);
        }
    }

    /** Call this on every BeatMapper beat event. */
    public void onBeat(int beatNumber) {
        // Cascade bars: each beat shifts the "spike" across bars
        for (int i = 0; i < barHeights.length; i++) {
            double phase = ((beatNumber + i) % barHeights.length) / (double) barHeights.length;
            barHeights[i] = Constants.BEAT_BAR_MAX_H * (0.3 + 0.7 * Math.abs(Math.sin(phase * Math.PI)));
        }
        // Centre spike
        barHeights[barHeights.length / 2] = Constants.BEAT_BAR_MAX_H;
    }

    @Override
    public void reset() {
        totalTime = 0;
        for (int i = 0; i < barHeights.length; i++) barHeights[i] = 0;
    }

    // ── Render ────────────────────────────────────────────────────────────────
    @Override
    public void render(GraphicsContext gc) {
        GameEngine  eng   = GameEngine.getInstance();
        ScoreManager sm   = ScoreManager.getInstance();
        double progress   = eng.getProgressPercent();
        int attempts      = sm.getCurrentAttempts();
        int coins         = sm.getSessionCoins();

        gc.save();

        // ── Top bar background strip ──────────────────────────────────────────
        gc.setFill(Color.color(0.04, 0.02, 0.12, 0.75));
        gc.fillRect(0, 0, W, 48);
        gc.setStroke(Color.web(Constants.COLOR_CYAN, 0.3));
        gc.setLineWidth(1.0);
        gc.strokeLine(0, 48, W, 48);

        // ── Attempt counter (top-left) ────────────────────────────────────────
        gc.setFont(fontMed);
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFill(Color.web(Constants.COLOR_CYAN, 0.5));
        gc.fillText("ATTEMPT", 18, 20);
        gc.setFill(Color.web(Constants.COLOR_CYAN));
        gc.setFont(Font.font("Monospace", FontWeight.BOLD, 26));
        gc.fillText("#" + attempts, 18, 42);

        // ── Progress bar (top-centre) ─────────────────────────────────────────
        double barX = (W - Constants.PROGRESS_BAR_W) / 2;
        double barY = 10;
        double barW = Constants.PROGRESS_BAR_W;
        double barH = Constants.PROGRESS_BAR_H;

        // Background track
        gc.setFill(Color.color(0.1, 0.05, 0.25, 0.8));
        gc.fillRoundRect(barX, barY, barW, barH, 6, 6);

        // Filled portion
        double filled = barW * progress / 100.0;
        if (filled > 0) {
            gc.setFill(Color.web(Constants.COLOR_CYAN));
            gc.fillRoundRect(barX, barY, filled, barH, 6, 6);

            // Glow tip
            gc.setFill(Color.web(Constants.COLOR_WHITE, 0.8));
            gc.fillOval(barX + filled - 5, barY - 2, 10, barH + 4);
        }

        // Track border
        gc.setStroke(Color.web(Constants.COLOR_CYAN, 0.35));
        gc.setLineWidth(1.0);
        gc.strokeRoundRect(barX, barY, barW, barH, 6, 6);

        // Percent label
        gc.setFont(fontSmall);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.web(Constants.COLOR_WHITE));
        gc.fillText(String.format("%.0f%%", progress), W / 2, 38);

        // ── Coin counter (top-right) ──────────────────────────────────────────
        gc.setTextAlign(TextAlignment.RIGHT);
        gc.setFont(fontMed);
        gc.setFill(Color.web(Constants.COLOR_YELLOW));
        gc.fillText("⬡ " + coins, W - 18, 30);

        // ── Beat visualiser (bottom strip) ────────────────────────────────────
        renderBeatVisualiser(gc, eng);

        gc.restore();
    }

    private void renderBeatVisualiser(GraphicsContext gc, GameEngine eng) {
        // Pulse all bars gently with BeatMapper phase
        BeatMapper bm = eng.getBeatMapper();
        if (bm == null) return;

        double phase = bm.getBeatPhase();
        double pulse = 1.0 - AnimationFrame.easeOut(phase) * 0.4;

        int count = Constants.BEAT_BAR_COUNT;
        double bw = Constants.BEAT_BAR_W;
        double gap = 4.0;
        double totalW = count * (bw + gap) - gap;
        double startX = W / 2 - totalW / 2;
        double baseY  = Constants.WINDOW_HEIGHT - 18;

        for (int i = 0; i < count; i++) {
            double h  = (barHeights[i] + 4) * pulse;
            double bx = startX + i * (bw + gap);
            double by = baseY - h;

            // Glow
            gc.setFill(Color.web(Constants.COLOR_CYAN, 0.15));
            gc.fillRoundRect(bx - 2, by - 2, bw + 4, h + 4, 3, 3);

            // Bar
            gc.setFill(Color.web(Constants.COLOR_CYAN, 0.7 + 0.3 * (h / Constants.BEAT_BAR_MAX_H)));
            gc.fillRoundRect(bx, by, bw, h, 2, 2);
        }
    }
}
