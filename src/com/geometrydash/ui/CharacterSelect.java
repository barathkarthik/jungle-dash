package com.geometrydash.ui;

import com.geometrydash.utils.Constants;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * OOP Concept: Encapsulation — character selection state and rendering are
 * entirely contained here; MenuScreen only queries getSelected().
 *
 * Renders 3 clickable character preview boxes.
 * OOP Concept: Polymorphism — each character preview draws its own shape
 * using the same drawPreview() dispatch (same pattern as Player.render).
 */
public class CharacterSelect {

    public static final String[] CHARACTERS = {"MONKEY", "PARROT", "FROG"};
    private static final String[] LABELS     = {"MONKEY", "PARROT", "FROG"};

    private int    selectedIndex = 0;
    private double pulseTimer    = 0;

    private static final double BOX_W   = 90;
    private static final double BOX_H   = 90;
    private static final double GAP     = 24;
    private static final double TOTAL_W = 3 * BOX_W + 2 * GAP;

    /** Call each frame. */
    public void update(double dt) { pulseTimer += dt * 2.5; }

    /**
     * Render the character selection row centred at (centreX, topY).
     */
    public void render(GraphicsContext gc, double centreX, double topY) {
        double startX = centreX - TOTAL_W / 2;
        Font labelFont = Font.font("Monospace", FontWeight.BOLD, 12);

        for (int i = 0; i < CHARACTERS.length; i++) {
            double bx = startX + i * (BOX_W + GAP);
            boolean sel = (i == selectedIndex);

            // Box background
            gc.setFill(sel
                ? Color.web(Constants.COLOR_CYAN, 0.12)
                : Color.color(0.1, 0.05, 0.2, 0.6));
            gc.fillRoundRect(bx, topY, BOX_W, BOX_H, 8, 8);

            // Border glow if selected
            if (sel) {
                double glow = 0.6 + 0.4 * Math.sin(pulseTimer);
                gc.setStroke(Color.web(Constants.COLOR_CYAN, glow));
                gc.setLineWidth(2.5);
            } else {
                gc.setStroke(Color.web(Constants.COLOR_CYAN, 0.2));
                gc.setLineWidth(1.0);
            }
            gc.strokeRoundRect(bx, topY, BOX_W, BOX_H, 8, 8);

            // Character preview
            double cx = bx + BOX_W / 2;
            double cy = topY + BOX_H / 2 - 6;
            double r  = 22;
            gc.save();
            gc.translate(cx, cy);
            drawPreview(gc, CHARACTERS[i], r, sel);
            gc.restore();

            // Label
            gc.setFont(labelFont);
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFill(sel ? Color.web(Constants.COLOR_CYAN) : Color.web(Constants.COLOR_WHITE, 0.5));
            gc.fillText(LABELS[i], cx, topY + BOX_H - 8);
        }
    }

    private void drawPreview(GraphicsContext gc, String type, double r, boolean sel) {
        switch (type) {
            case "PARROT" -> {
                // Wings
                gc.setFill(Color.web("#81C784", sel ? 0.85 : 0.45));
                gc.fillOval(-r * 1.2, -r * 0.25, r * 0.75, r * 0.85);
                gc.fillOval(r * 0.45, -r * 0.25, r * 0.75, r * 0.85);
                // Body
                gc.setFill(sel ? Color.web("#FF6B35") : Color.web("#FF6B35", 0.55));
                gc.fillOval(-r, -r, r * 2, r * 2);
                // Belly
                gc.setFill(sel ? Color.web("#4FC3F7") : Color.web("#4FC3F7", 0.5));
                gc.fillOval(-r * 0.50, -r * 0.20, r * 1.0, r * 0.85);
                // Crest
                gc.setFill(sel ? Color.web("#FFD700") : Color.web("#FFD700", 0.5));
                gc.fillOval(-r * 0.10, -r * 1.15, r * 0.22, r * 0.42);
                // Eyes
                gc.setFill(Color.WHITE);
                gc.fillOval(-r * 0.55, -r * 0.38, r * 0.38, r * 0.35);
                gc.fillOval(r * 0.17, -r * 0.38, r * 0.38, r * 0.35);
                gc.setFill(Color.web("#0A0A0A"));
                gc.fillOval(-r * 0.44, -r * 0.28, r * 0.17, r * 0.17);
                gc.fillOval(r * 0.27, -r * 0.28, r * 0.17, r * 0.17);
                // Beak
                gc.setFill(Color.web("#FF8C00"));
                gc.fillPolygon(new double[]{-r*0.18, r*0.18, 0}, new double[]{r*0.28, r*0.28, r*0.55}, 3);
            }
            case "FROG" -> {
                Color col = sel ? Color.web("#4CAF50") : Color.web("#4CAF50", 0.52);
                // Eye bumps
                gc.setFill(col);
                gc.fillOval(-r * 0.72, -r * 0.75, r * 0.50, r * 0.42);
                gc.fillOval(r * 0.22, -r * 0.75, r * 0.50, r * 0.42);
                // Body
                gc.fillOval(-r, -r * 0.65, r * 2, r * 1.55);
                // Belly
                gc.setFill(Color.web("#A5D6A7", sel ? 0.9 : 0.5));
                gc.fillOval(-r * 0.50, -r * 0.10, r * 1.0, r * 0.80);
                // Eyes
                gc.setFill(Color.WHITE);
                gc.fillOval(-r * 0.70, -r * 0.82, r * 0.45, r * 0.42);
                gc.fillOval(r * 0.25, -r * 0.82, r * 0.45, r * 0.42);
                gc.setFill(Color.web("#0A1A0A"));
                gc.fillOval(-r * 0.56, -r * 0.72, r * 0.18, r * 0.18);
                gc.fillOval(r * 0.38, -r * 0.72, r * 0.18, r * 0.18);
                // Smile
                gc.setStroke(Color.web("#1A4A1A", sel ? 1.0 : 0.55));
                gc.setLineWidth(2.0);
                gc.strokeArc(-r * 0.45, r * 0.25, r * 0.90, r * 0.40, 200, -160, javafx.scene.shape.ArcType.OPEN);
            }
            default -> { // MONKEY
                Color col  = sel ? Color.web("#7B4022") : Color.web("#7B4022", 0.55);
                Color face = sel ? Color.web("#C4784B") : Color.web("#C4784B", 0.52);
                // Ears
                gc.setFill(col);
                gc.fillOval(-r * 0.98, -r * 0.55, r * 0.50, r * 0.45);
                gc.fillOval(r * 0.48, -r * 0.55, r * 0.50, r * 0.45);
                // Body
                gc.fillOval(-r, -r, r * 2, r * 2);
                // Muzzle
                gc.setFill(face);
                gc.fillOval(-r * 0.50, -r * 0.08, r * 1.0, r * 0.72);
                // Eyes
                gc.setFill(Color.WHITE);
                gc.fillOval(-r * 0.55, -r * 0.38, r * 0.32, r * 0.30);
                gc.fillOval(r * 0.23, -r * 0.38, r * 0.32, r * 0.30);
                gc.setFill(Color.web("#1A0800"));
                gc.fillOval(-r * 0.45, -r * 0.29, r * 0.15, r * 0.15);
                gc.fillOval(r * 0.30, -r * 0.29, r * 0.15, r * 0.15);
                // Smile
                gc.setStroke(Color.web("#4A1E08", sel ? 1.0 : 0.55));
                gc.setLineWidth(1.8);
                gc.strokeArc(-r * 0.28, r * 0.30, r * 0.56, r * 0.28, 200, -160, javafx.scene.shape.ArcType.OPEN);
            }
        }
    }

    /**
     * Handle a mouse click. Returns true if a character box was hit.
     * @param mouseX click X in canvas coordinates
     * @param mouseY click Y in canvas coordinates
     * @param centreX same centreX passed to render()
     * @param topY    same topY passed to render()
     */
    public boolean handleClick(double mouseX, double mouseY, double centreX, double topY) {
        double startX = centreX - TOTAL_W / 2;
        for (int i = 0; i < CHARACTERS.length; i++) {
            double bx = startX + i * (BOX_W + GAP);
            if (mouseX >= bx && mouseX <= bx + BOX_W
                    && mouseY >= topY && mouseY <= topY + BOX_H) {
                selectedIndex = i;
                return true;
            }
        }
        return false;
    }

    public String getSelected()      { return CHARACTERS[selectedIndex]; }
    public int    getSelectedIndex() { return selectedIndex; }

    public static double getTotalWidth() { return TOTAL_W; }
    public static double getBoxHeight()  { return BOX_H; }
}
