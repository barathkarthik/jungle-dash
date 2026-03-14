package com.geometrydash.collectibles;

import com.geometrydash.score.ScoreManager;
import com.geometrydash.utils.Constants;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * OOP Concept: Inheritance — Coin extends Collectible → extends GameObject.
 * OOP Concept: Polymorphism — collect() triggers score update and marks as inactive.
 *
 * A coin is a hexagonal pickup that pulses with an electric-yellow glow.
 * When collected it triggers a particle burst and score increment.
 */
public class Coin extends Collectible {

    private static final double SIZE = 24.0;

    private double pulseTimer;     // drives the pulsing glow animation
    private double collectTimer;   // if > 0, plays collection animation before deactivating

    public Coin(double x, double y, double scrollSpeed) {
        // y is given as offset from ground (negative = above ground)
        super(x, Constants.GROUND_Y + y - SIZE / 2, SIZE, scrollSpeed);
        this.pulseTimer   = 0.0;
        this.collectTimer = 0.0;
    }

    @Override
    public void update(double dt) {
        x -= scrollSpeed * dt;
        pulseTimer += dt * 4.0;

        if (collected) {
            collectTimer += dt;
            y            -= 60 * dt;  // float upward after collection
            if (collectTimer > 0.35) active = false;
        }

        if (x + width < -100) active = false;
    }

    /**
     * Mark as collected and add score.
     * OOP Concept: Polymorphism — the engine calls collect() without knowing the type.
     */
    @Override
    public void collect() {
        if (!collected) {
            collected = true;
            ScoreManager.getInstance().addCoin();
        }
    }

    @Override
    public Rectangle2D getBounds() {
        if (collected) return new Rectangle2D(0, 0, 0, 0); // no collision after collected
        double s = SIZE / 2 - 3;
        double cx = x + SIZE / 2;
        double cy = y + SIZE / 2;
        return new Rectangle2D(cx - s, cy - s, s * 2, s * 2);
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active) return;
        gc.save();

        double cx = x + SIZE / 2;
        double cy = y + SIZE / 2;
        double r  = SIZE / 2;

        // Collection pop animation
        if (collected) {
            double scale = 1.0 + collectTimer * 3.0;
            double alpha = 1.0 - collectTimer / 0.35;
            gc.setGlobalAlpha(alpha);
            gc.translate(cx, cy);
            gc.scale(scale, scale);
            gc.translate(-cx, -cy);
        }

        double pulse = 0.85 + 0.15 * Math.sin(pulseTimer);

        // Outer glow
        gc.setGlobalAlpha(gc.getGlobalAlpha() * 0.3 * pulse);
        gc.setFill(Color.web(Constants.COLOR_YELLOW));
        gc.fillOval(cx - r - 6, cy - r - 6, (r + 6) * 2, (r + 6) * 2);

        // Hexagon body
        gc.setGlobalAlpha(collected ? (1.0 - collectTimer / 0.35) : 1.0);
        gc.setFill(Color.web(Constants.COLOR_YELLOW));
        drawHexagon(gc, cx, cy, r * pulse);

        // Bright centre
        gc.setFill(Color.web("#FFFFFF", 0.8));
        gc.fillOval(cx - r * 0.3, cy - r * 0.3, r * 0.6, r * 0.6);

        // Border
        gc.setStroke(Color.web("#FFD700"));
        gc.setLineWidth(1.5);
        drawHexagonStroke(gc, cx, cy, r * pulse);

        gc.restore();
    }

    private void drawHexagon(GraphicsContext gc, double cx, double cy, double r) {
        double[] xs = new double[6];
        double[] ys = new double[6];
        for (int i = 0; i < 6; i++) {
            double angle = Math.toRadians(60 * i - 30);
            xs[i] = cx + r * Math.cos(angle);
            ys[i] = cy + r * Math.sin(angle);
        }
        gc.fillPolygon(xs, ys, 6);
    }

    private void drawHexagonStroke(GraphicsContext gc, double cx, double cy, double r) {
        double[] xs = new double[6];
        double[] ys = new double[6];
        for (int i = 0; i < 6; i++) {
            double angle = Math.toRadians(60 * i - 30);
            xs[i] = cx + r * Math.cos(angle);
            ys[i] = cy + r * Math.sin(angle);
        }
        gc.strokePolygon(xs, ys, 6);
    }

    @Override
    public String getType() { return "COIN"; }
}
