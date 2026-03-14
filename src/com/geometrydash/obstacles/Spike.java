package com.geometrydash.obstacles;

import com.geometrydash.utils.Constants;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * OOP Concept: Inheritance — extends Obstacle → extends GameObject.
 * OOP Concept: Polymorphism — render() draws a grey stone stalagmite/stalactite.
 *
 * ceiling=false → jagged stone spike pointing upward from ground.
 * ceiling=true  → hanging stone stalactite pointing downward.
 */
public class Spike extends Obstacle {

    private static final double SPIKE_W = 40.0;
    private static final double SPIKE_H = 40.0;

    private final boolean ceiling;

    public Spike(double x, double scrollSpeed) {
        this(x, scrollSpeed, false);
    }

    public Spike(double x, double scrollSpeed, boolean ceiling) {
        super(x,
              ceiling ? Constants.CEILING_Y : Constants.GROUND_Y - SPIKE_H,
              SPIKE_W, SPIKE_H,
              scrollSpeed);
        this.ceiling = ceiling;
    }

    @Override
    public Rectangle2D getBounds() {
        double shrinkX = 8.0;
        double shrinkY = 6.0;
        return new Rectangle2D(
            x + shrinkX,
            ceiling ? y : y + shrinkY,
            width  - shrinkX * 2,
            height - shrinkY
        );
    }

    @Override
    public void render(GraphicsContext gc) {
        gc.save();

        double tipX  = x + width / 2;
        double baseY, tipY;

        if (!ceiling) {
            baseY = y + height;
            tipY  = y;
        } else {
            baseY = y;
            tipY  = y + height;
        }

        // Soft shadow beneath
        gc.setGlobalAlpha(0.18);
        gc.setFill(Color.color(0, 0, 0, 1));
        gc.fillPolygon(
            new double[]{ x - 3,  tipX,  x + width + 3 },
            new double[]{ baseY + (ceiling ? -3 : 3), tipY + (ceiling ? 3 : -3), baseY + (ceiling ? -3 : 3) },
            3
        );

        // Main stone body — dark grey
        gc.setGlobalAlpha(1.0);
        gc.setFill(Color.web("#4A4A4A"));
        gc.fillPolygon(
            new double[]{ x,     tipX,  x + width },
            new double[]{ baseY, tipY,  baseY      },
            3
        );

        // Left face highlight (lighter grey, gives chiselled 3D look)
        gc.setFill(Color.web("#6E6E6E"));
        gc.fillPolygon(
            new double[]{ x,     tipX,          tipX },
            new double[]{ baseY, tipY,           baseY },
            3
        );

        // Secondary left inner highlight
        gc.setFill(Color.web("#888888", 0.55));
        gc.fillPolygon(
            new double[]{ x + width * 0.08, tipX - width * 0.06, tipX },
            new double[]{ baseY,            tipY + (ceiling ? -height * 0.25 : height * 0.25), baseY },
            3
        );

        // Crack line across the stone
        gc.setStroke(Color.web("#2A2A2A", 0.70));
        gc.setLineWidth(1.0);
        if (!ceiling) {
            gc.strokeLine(tipX - 4, tipY + height * 0.35, tipX + 6, tipY + height * 0.58);
            gc.strokeLine(tipX + 6, tipY + height * 0.58, tipX + 2, tipY + height * 0.75);
        } else {
            gc.strokeLine(tipX - 4, baseY + height * 0.35, tipX + 6, baseY + height * 0.58);
            gc.strokeLine(tipX + 6, baseY + height * 0.58, tipX + 2, baseY + height * 0.75);
        }

        // Outline
        gc.setStroke(Color.web("#2E2E2E", 0.85));
        gc.setLineWidth(1.5);
        gc.strokePolygon(
            new double[]{ x,     tipX,  x + width },
            new double[]{ baseY, tipY,  baseY      },
            3
        );

        gc.restore();
    }

    @Override
    public String getType() { return ceiling ? "SPIKE_CEIL" : "SPIKE"; }
}
