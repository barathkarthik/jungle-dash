package com.geometrydash.obstacles;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * OOP Concept: Inheritance — extends Obstacle.
 * OOP Concept: Polymorphism — update() adds sinusoidal movement; render() draws
 *              a tumbling grey boulder floating through the air.
 */
public class FlyingObstacle extends Obstacle {

    private static final double SIZE = 36.0;

    private final double baseY;
    private final double amplitude;
    private final double frequency;
    private double phase;
    private double spinAngle;   // slow visual rotation for tumbling effect

    public FlyingObstacle(double x, double y, double scrollSpeed) {
        super(x, y - SIZE / 2, SIZE, SIZE, scrollSpeed);
        this.baseY     = y - SIZE / 2;
        this.amplitude = 55.0;
        this.frequency = 2.2;
        this.phase     = 0.0;
        this.spinAngle = 0.0;
    }

    public FlyingObstacle(double x, double y, double scrollSpeed,
                          double amplitude, double frequency) {
        super(x, y - SIZE / 2, SIZE, SIZE, scrollSpeed);
        this.baseY      = y - SIZE / 2;
        this.amplitude  = amplitude;
        this.frequency  = frequency;
        this.phase      = 0.0;
        this.spinAngle  = 0.0;
    }

    @Override
    public void update(double dt) {
        x -= scrollSpeed * dt;
        if (x + width < -100) { active = false; return; }
        phase     += frequency * dt;
        y          = baseY + amplitude * Math.sin(phase);
        spinAngle  = (spinAngle + 28 * dt) % 360;  // slow tumble
    }

    @Override
    public Rectangle2D getBounds() {
        double shrink = 6.0;
        return new Rectangle2D(x + shrink, y + shrink,
                               width - shrink * 2, height - shrink * 2);
    }

    @Override
    public void render(GraphicsContext gc) {
        gc.save();
        double cx = x + width / 2;
        double cy = y + height / 2;
        double r  = width / 2;

        // Faint ground-shadow ellipse
        gc.setGlobalAlpha(0.15);
        gc.setFill(Color.color(0, 0, 0));
        gc.fillOval(cx - r * 0.9, cy + r * 0.65, r * 1.8, r * 0.4);

        gc.setGlobalAlpha(1.0);

        // Rotate canvas for tumbling effect
        gc.translate(cx, cy);
        gc.rotate(spinAngle);

        // Base boulder shape — dark grey
        gc.setFill(Color.web("#4E4E4E"));
        gc.fillOval(-r, -r, r * 2, r * 2);

        // Lighter highlight lobe (top-left) — simulates ambient light
        gc.setFill(Color.web("#787878"));
        gc.fillOval(-r * 0.65, -r * 0.72, r * 1.1, r * 0.95);

        // Small bright specular spot
        gc.setFill(Color.web("#A0A0A0", 0.70));
        gc.fillOval(-r * 0.30, -r * 0.55, r * 0.38, r * 0.30);

        // Dark underside shadow
        gc.setFill(Color.web("#282828", 0.55));
        gc.fillOval(-r * 0.80, r * 0.28, r * 1.60, r * 0.60);

        // Crack lines across the boulder
        gc.setStroke(Color.web("#1E1E1E", 0.75));
        gc.setLineWidth(1.2);
        gc.strokeLine(-r * 0.10, -r * 0.40,  r * 0.35,  r * 0.15);
        gc.strokeLine( r * 0.35,  r * 0.15,  r * 0.20,  r * 0.50);
        gc.strokeLine(-r * 0.45,  r * 0.10, -r * 0.15,  r * 0.45);

        // Small pebble chip detail
        gc.setFill(Color.web("#363636"));
        gc.fillOval( r * 0.30, -r * 0.60, r * 0.25, r * 0.20);
        gc.fillOval(-r * 0.55,  r * 0.35, r * 0.20, r * 0.17);

        // Outline
        gc.setStroke(Color.web("#202020", 0.90));
        gc.setLineWidth(1.8);
        gc.strokeOval(-r, -r, r * 2, r * 2);

        gc.restore();
    }

    @Override
    public String getType() { return "FLYING"; }
}
