package com.geometrydash.level;

import com.geometrydash.interfaces.Animatable;
import com.geometrydash.interfaces.Renderable;
import com.geometrydash.utils.Constants;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;

import java.util.Random;

/**
 * OOP Concept: Abstraction via Renderable + Animatable interfaces.
 * OOP Concept: Encapsulation — the 3 parallax layers are private implementation details.
 *
 * Renders a bright JUNGLE FOREST parallax background with 3 independent scroll layers:
 *   Layer 1 (slowest 0.05x) — Distant misty tree silhouettes
 *   Layer 2 (0.20x)         — Mid-forest tree clusters with trunks
 *   Layer 3 (0.50x)         — Close foreground tree trunks flying past
 *
 * Sky, sun, clouds, and animated grass ground strip complete the scene.
 */
public class Background implements Renderable, Animatable {

    private static final double W = Constants.WINDOW_WIDTH;
    private static final double H = Constants.WINDOW_HEIGHT;

    // ── Layer 1: Far misty trees (0.05x) ─────────────────────────────────────
    private static final int FAR_COUNT = 22;
    private final double[] farX, farH, farR, farSway;
    private double offset1;

    // ── Layer 2: Mid-forest trees (0.20x) ─────────────────────────────────────
    private static final int MID_COUNT = 14;
    private final double[] midX, midH, midR;
    private double offset2;

    // ── Layer 3: Near foreground trunks (0.50x) ───────────────────────────────
    private static final int NEAR_COUNT = 9;
    private final double[] nearX, nearH, nearTW;
    private double offset3;

    // ── Animation timers ──────────────────────────────────────────────────────
    private double groundPulse;
    private double sunGlow;

    public Background() {
        Random rng = new Random(42L);
        double tileW = W * 2;

        // Far trees
        farX   = new double[FAR_COUNT];
        farH   = new double[FAR_COUNT];
        farR   = new double[FAR_COUNT];
        farSway = new double[FAR_COUNT];
        for (int i = 0; i < FAR_COUNT; i++) {
            farX[i]    = (double) i / FAR_COUNT * tileW + rng.nextDouble() * (tileW / FAR_COUNT * 0.6);
            farH[i]    = 55 + rng.nextDouble() * 110;
            farR[i]    = 28 + rng.nextDouble() * 55;
            farSway[i] = rng.nextDouble() * Math.PI * 2;
        }

        // Mid trees
        midX = new double[MID_COUNT];
        midH = new double[MID_COUNT];
        midR = new double[MID_COUNT];
        for (int i = 0; i < MID_COUNT; i++) {
            midX[i] = (double) i / MID_COUNT * tileW + rng.nextDouble() * (tileW / MID_COUNT * 0.5);
            midH[i] = 110 + rng.nextDouble() * 200;
            midR[i] = 45 + rng.nextDouble() * 85;
        }

        // Near trunks
        nearX  = new double[NEAR_COUNT];
        nearH  = new double[NEAR_COUNT];
        nearTW = new double[NEAR_COUNT];
        for (int i = 0; i < NEAR_COUNT; i++) {
            nearX[i]  = (double) i / NEAR_COUNT * tileW + rng.nextDouble() * (tileW / NEAR_COUNT * 0.4);
            nearH[i]  = 370 + rng.nextDouble() * 260;
            nearTW[i] = 32 + rng.nextDouble() * 42;
        }
    }

    @Override
    public void update(double dt) {
        update(dt, 320.0);
    }

    /** Update with the actual game speed for accurate parallax. */
    public void update(double dt, double gameSpeed) {
        offset1     += gameSpeed * dt * 0.05;
        offset2     += gameSpeed * dt * 0.20;
        offset3     += gameSpeed * dt * 0.50;
        groundPulse += dt * 2.0;
        sunGlow     += dt * 1.4;
    }

    @Override
    public void render(GraphicsContext gc) {
        renderSky(gc);
        renderFarTrees(gc);
        renderMidTrees(gc);
        renderNearTrees(gc);
        renderGround(gc);
    }

    // ── Sky + sun + clouds ────────────────────────────────────────────────────

    private void renderSky(GraphicsContext gc) {
        // Bright sky gradient: deep blue → light sky → warm golden horizon
        LinearGradient sky = new LinearGradient(
            0, 0, 0, Constants.GROUND_Y, false, CycleMethod.NO_CYCLE,
            new Stop(0.00, Color.web("#2E86C1")),   // rich sky blue
            new Stop(0.45, Color.web("#82CFE8")),   // lighter mid-sky
            new Stop(0.82, Color.web("#C8E8F5")),   // pale at horizon
            new Stop(1.00, Color.web("#FFF4BB"))    // warm golden glow near ground
        );
        gc.setFill(sky);
        gc.fillRect(0, 0, W, Constants.GROUND_Y);

        // ── Sun (upper right) ─────────────────────────────────────────────────
        double sunX = W * 0.82;
        double sunY = H * 0.14;
        double glow = 0.5 + 0.5 * Math.sin(sunGlow);

        // Radiant rays
        gc.setFill(Color.color(1.0, 0.95, 0.5, 0.055 + 0.025 * glow));
        for (int i = 0; i < 10; i++) {
            double angle = i * Math.PI / 5 + sunGlow * 0.18;
            double len   = 90 + 28 * glow;
            double[] rx  = { sunX,
                             sunX + Math.cos(angle - 0.10) * len,
                             sunX + Math.cos(angle + 0.10) * len };
            double[] ry  = { sunY,
                             sunY + Math.sin(angle - 0.10) * len,
                             sunY + Math.sin(angle + 0.10) * len };
            gc.fillPolygon(rx, ry, 3);
        }
        // Outer halo
        gc.setFill(Color.color(1.0, 0.93, 0.4, 0.09 + 0.04 * glow));
        gc.fillOval(sunX - 58, sunY - 58, 116, 116);
        // Mid glow
        gc.setFill(Color.color(1.0, 0.96, 0.55, 0.22));
        gc.fillOval(sunX - 40, sunY - 40, 80, 80);
        // Core
        gc.setFill(Color.color(1.0, 0.99, 0.72));
        gc.fillOval(sunX - 28, sunY - 28, 56, 56);
        gc.setFill(Color.color(1.0, 1.0, 0.9));
        gc.fillOval(sunX - 18, sunY - 18, 36, 36);

        renderClouds(gc);
    }

    private void renderClouds(GraphicsContext gc) {
        // Fluffy clouds scrolling slowly
        double[][] clouds = {
            { W * 0.13, H * 0.10, 105, 42 },
            { W * 0.40, H * 0.07, 145, 50 },
            { W * 0.66, H * 0.13, 88, 32 },
            { W * 1.10, H * 0.09, 120, 44 },
        };
        for (double[] c : clouds) {
            double cx = ((c[0] - offset1 * 0.35) % (W * 1.4) + W * 1.4) % (W * 1.4);
            double cy = c[1];
            double cw = c[2], ch = c[3];
            gc.setFill(Color.color(1.0, 1.0, 1.0, 0.82));
            gc.fillOval(cx - cw * 0.50, cy - ch * 0.50, cw, ch);
            gc.fillOval(cx - cw * 0.28, cy - ch * 0.80, cw * 0.62, ch * 0.72);
            gc.fillOval(cx + cw * 0.12, cy - ch * 0.70, cw * 0.58, ch * 0.68);
            gc.fillOval(cx - cw * 0.12, cy - ch * 0.60, cw * 0.50, ch * 0.55);
        }
    }

    // ── Layer 1: Far misty trees ──────────────────────────────────────────────

    private void renderFarTrees(GraphicsContext gc) {
        double groundY = Constants.GROUND_Y;
        double tileW   = W * 2;

        for (int tile = -1; tile <= 1; tile++) {
            double off = tile * tileW - (offset1 % tileW);
            for (int i = 0; i < FAR_COUNT; i++) {
                double tx = farX[i] + off;
                if (tx + farR[i] < -60 || tx - farR[i] > W + 60) continue;
                double ty    = groundY - farH[i];
                double sway  = Math.sin(farSway[i] + groundPulse * 0.38) * 2.8;

                // Slender trunk
                gc.setFill(Color.web("#8D6E63", 0.45));
                gc.fillRect(tx - 4 + sway * 0.2, ty, 8, farH[i]);

                // Misty canopy
                gc.setFill(Color.web("#A8C8A0", 0.50));
                gc.fillOval(tx - farR[i] + sway, ty - farR[i] * 0.75,
                            farR[i] * 2, farR[i] * 1.55);
                gc.setFill(Color.web("#BDD8B5", 0.35));
                gc.fillOval(tx - farR[i] * 0.80 + sway * 1.1, ty - farR[i] * 1.25,
                            farR[i] * 1.65, farR[i] * 1.25);
            }
        }
    }

    // ── Layer 2: Mid-forest trees ─────────────────────────────────────────────

    private void renderMidTrees(GraphicsContext gc) {
        double groundY = Constants.GROUND_Y;
        double tileW   = W * 2;

        for (int tile = -1; tile <= 1; tile++) {
            double off = tile * tileW - (offset2 % tileW);
            for (int i = 0; i < MID_COUNT; i++) {
                double tx = midX[i] + off;
                if (tx + midR[i] < -90 || tx - midR[i] > W + 90) continue;
                double ty       = groundY - midH[i];
                double trunkW   = midH[i] * 0.10;

                // Trunk
                gc.setFill(Color.web("#5D4037"));
                gc.fillRoundRect(tx - trunkW / 2, ty + midR[i] * 0.5,
                                 trunkW, midH[i], 4, 4);
                // Bark highlight
                gc.setFill(Color.web("#795548", 0.45));
                gc.fillRoundRect(tx - trunkW * 0.20, ty + midR[i] * 0.5,
                                 trunkW * 0.40, midH[i], 2, 2);

                // Canopy — 3 overlapping layers for depth
                gc.setFill(Color.web("#1B5E20", 0.90));
                gc.fillOval(tx - midR[i], ty, midR[i] * 2, midR[i] * 1.85);
                gc.setFill(Color.web("#2E7D32", 0.72));
                gc.fillOval(tx - midR[i] * 0.88, ty - midR[i] * 0.52,
                            midR[i] * 1.76, midR[i] * 1.45);
                gc.setFill(Color.web("#43A047", 0.48));
                gc.fillOval(tx - midR[i] * 0.55, ty - midR[i] * 0.88,
                            midR[i] * 1.10, midR[i] * 0.92);
            }
        }
    }

    // ── Layer 3: Near foreground trunks ──────────────────────────────────────

    private void renderNearTrees(GraphicsContext gc) {
        double groundY = Constants.GROUND_Y;
        double tileW   = W * 2;

        for (int tile = -1; tile <= 1; tile++) {
            double off = tile * tileW - (offset3 % tileW);
            for (int i = 0; i < NEAR_COUNT; i++) {
                double tx = nearX[i] + off;
                double tw = nearTW[i];
                if (tx + tw * 3 < 0 || tx - tw * 3 > W) continue;
                double trunkH = nearH[i];
                double ty     = groundY - trunkH;

                // Thick dark trunk
                gc.setFill(Color.web("#3E2723"));
                gc.fillRoundRect(tx - tw / 2, ty, tw, trunkH, 6, 6);
                // Bark centre highlight
                gc.setFill(Color.web("#6D4C41", 0.55));
                gc.fillRoundRect(tx - tw * 0.20, ty, tw * 0.38, trunkH, 3, 3);

                // Root bumps
                gc.setFill(Color.web("#3E2723"));
                gc.fillOval(tx - tw * 1.0, groundY - 32, tw * 0.70, 32);
                gc.fillOval(tx + tw * 0.30, groundY - 26, tw * 0.68, 28);

                // Canopy (mostly off-screen top, just visible at edges)
                if (ty + trunkH * 0.12 > 0) {
                    gc.setFill(Color.web("#1B5E20", 0.85));
                    gc.fillOval(tx - tw * 2.8, ty - tw * 1.8,
                                tw * 5.6, tw * 3.8);
                }
            }
        }
    }

    // ── Ground strip ──────────────────────────────────────────────────────────

    private void renderGround(GraphicsContext gc) {
        double gy = Constants.GROUND_Y;
        double gh = Constants.GROUND_HEIGHT;

        // Grass gradient
        LinearGradient grass = new LinearGradient(
            0, gy, 0, gy + gh, false, CycleMethod.NO_CYCLE,
            new Stop(0.00, Color.web("#33691E")),   // bright top grass
            new Stop(0.28, Color.web("#2E7D32")),   // mid green
            new Stop(1.00, Color.web("#1B2E14"))    // dark soil
        );
        gc.setFill(grass);
        gc.fillRect(0, gy, W, gh);

        // Irregular grass-blade bumps along the top edge
        int blades = 38;
        double bStep = W / blades;
        for (int i = 0; i <= blades + 2; i++) {
            double bx    = i * bStep - (offset3 * 0.45 % bStep);
            double bumpH = 6 + 5 * Math.abs(Math.sin(i * 1.9 + groundPulse * 0.28));
            gc.setFill(Color.web("#558B2F"));
            gc.fillOval(bx - bStep * 0.28, gy - bumpH, bStep * 0.55, bumpH * 1.5);
            gc.setFill(Color.web("#7CB342", 0.55));
            gc.fillOval(bx - bStep * 0.14, gy - bumpH * 0.7, bStep * 0.28, bumpH * 1.1);
        }

        // Scattered wildflowers
        int flowers = 14;
        double fStep = W / flowers;
        for (int i = 0; i <= flowers + 2; i++) {
            double fx = i * fStep - (offset3 * 0.5 % fStep);
            double fy = gy + 8 + (i % 4) * 6;

            // Stem
            gc.setStroke(Color.web("#4CAF50", 0.8));
            gc.setLineWidth(1.5);
            gc.strokeLine(fx, gy + 1, fx, fy + 2);

            // Petal
            Color[] petals = {
                Color.web("#FF6B6B"), Color.web("#FFD54F"), Color.web("#FF8A65"),
                Color.web("#F48FB1"), Color.web("#CE93D8"), Color.web("#80DEEA")
            };
            gc.setFill(petals[i % petals.length]);
            gc.fillOval(fx - 5, fy - 4, 10, 8);

            // Centre
            gc.setFill(Color.web("#FFF9C4"));
            gc.fillOval(fx - 2.5, fy - 2.5, 5, 5);
        }

        // Ground line glow
        double glowA = 0.55 + 0.28 * Math.sin(groundPulse);
        gc.setStroke(Color.web("#8BC34A", glowA));
        gc.setLineWidth(2.5);
        gc.strokeLine(0, gy, W, gy);
    }

    @Override
    public void reset() {
        offset1     = 0;
        offset2     = 0;
        offset3     = 0;
        groundPulse = 0;
        sunGlow     = 0;
    }
}
