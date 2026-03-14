package com.geometrydash.obstacles;

import com.geometrydash.utils.Constants;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * OOP Concept: Inheritance — extends Obstacle.
 * Rendered as a rough grey stone block with chiselled edges and crack details.
 */
public class Block extends Obstacle {

    private static final double BLOCK_W = 40.0;
    private static final double BLOCK_H = 40.0;

    public Block(double x, double scrollSpeed) {
        super(x, Constants.GROUND_Y - BLOCK_H, BLOCK_W, BLOCK_H, scrollSpeed);
    }

    public Block(double x, double scrollSpeed, double customHeight) {
        super(x, Constants.GROUND_Y - customHeight, BLOCK_W, customHeight, scrollSpeed);
    }

    @Override
    public void render(GraphicsContext gc) {
        gc.save();

        double bx = x, by = y, bw = width, bh = height;

        // Drop shadow
        gc.setGlobalAlpha(0.22);
        gc.setFill(Color.color(0, 0, 0));
        gc.fillRect(bx + 4, by + 4, bw, bh);

        gc.setGlobalAlpha(1.0);

        // Main stone face — mid grey
        gc.setFill(Color.web("#575757"));
        gc.fillRect(bx, by, bw, bh);

        // Top face (lighter — catches light)
        gc.setFill(Color.web("#7C7C7C"));
        gc.fillRect(bx, by, bw, 6);

        // Right face (darker — in shadow)
        gc.setFill(Color.web("#383838"));
        gc.fillRect(bx + bw - 5, by + 6, 5, bh - 6);

        // Mortar / grout lines (horizontal band divisions)
        gc.setStroke(Color.web("#2D2D2D", 0.65));
        gc.setLineWidth(1.0);
        double bandH = 13.0;
        for (double lineY = by + bandH; lineY < by + bh - 2; lineY += bandH) {
            gc.strokeLine(bx + 1, lineY, bx + bw - 1, lineY);
        }
        // Vertical mid-seam (offset on alternating bands for brick look)
        double seam1 = bx + bw * 0.5;
        double seam2 = bx + bw * 0.25;
        gc.strokeLine(seam1, by + 1,    seam1, by + bandH - 1);
        gc.strokeLine(seam2, by + bandH + 1, seam2, by + bandH * 2 - 1);
        gc.strokeLine(seam1, by + bandH * 2 + 1, seam1, by + bh - 1);

        // Diagonal crack
        gc.setStroke(Color.web("#1A1A1A", 0.60));
        gc.setLineWidth(1.0);
        gc.strokeLine(bx + bw * 0.30, by + bh * 0.20,
                      bx + bw * 0.55, by + bh * 0.55);
        gc.strokeLine(bx + bw * 0.55, by + bh * 0.55,
                      bx + bw * 0.45, by + bh * 0.80);

        // Outer border
        gc.setStroke(Color.web("#252525", 0.90));
        gc.setLineWidth(1.5);
        gc.strokeRect(bx, by, bw, bh);

        gc.restore();
    }

    @Override
    public String getType() { return "BLOCK"; }
}
