package com.geometrydash.ui;

import com.geometrydash.interfaces.Animatable;
import com.geometrydash.interfaces.Renderable;
import com.geometrydash.score.ScoreManager;
import com.geometrydash.utils.AnimationFrame;
import com.geometrydash.utils.Constants;
import com.geometrydash.utils.ParticleSystem;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * OOP Concept: Encapsulation + Abstraction via Renderable/Animatable.
 * Jungle-themed win screen: transparent canopy overlay, wood-plank stats board,
 * leaf confetti, and carved-sign buttons.
 */
public class WinScreen implements Renderable, Animatable {

    private static final double W = Constants.WINDOW_WIDTH;
    private static final double H = Constants.WINDOW_HEIGHT;

    // Buttons
    private static final double BTN_W      = 190;
    private static final double BTN_H      = 52;
    private static final double BTN_Y      = H * 0.76;
    private static final double BTN_AGAIN_X = W / 2 - BTN_W - 18;
    private static final double BTN_MENU_X  = W / 2 + 18;

    private double  totalTime;
    private double  revealProgress;
    private boolean visible;
    private final ParticleSystem confetti;

    // Leaf positions for scattered static decoration
    private final double[][] leaves;

    public WinScreen() {
        confetti = new ParticleSystem();
        // Pre-generate random leaf decorations (fixed per session)
        leaves = new double[18][3]; // [x, y, angle]
        java.util.Random rng = new java.util.Random(42);
        for (double[] leaf : leaves) {
            leaf[0] = rng.nextDouble() * W;
            leaf[1] = rng.nextDouble() * H * 0.85;
            leaf[2] = rng.nextDouble() * 360;
        }
    }

    public void show() {
        visible        = true;
        totalTime      = 0;
        revealProgress = 0;
        confetti.reset();
        confetti.emitWin(W / 2, H / 3);
        confetti.emitWin(W * 0.15, H * 0.4);
        confetti.emitWin(W * 0.85, H * 0.4);
    }

    public void hide()         { visible = false; }
    public boolean isVisible() { return visible; }

    @Override
    public void update(double dt) {
        if (!visible) return;
        totalTime      += dt;
        revealProgress  = Math.min(1.0, revealProgress + dt * 2.2);
        confetti.update(dt);
        if (totalTime < 4.0 && Math.random() < dt * 3) {
            confetti.emitWin(Math.random() * W, Math.random() * H * 0.4);
        }
    }

    @Override
    public void reset() { visible = false; totalTime = 0; confetti.reset(); }

    @Override
    public void render(GraphicsContext gc) {
        if (!visible) return;
        double ease = AnimationFrame.easeOut(revealProgress);
        gc.save();

        // ── 1. Soft jungle canopy overlay — translucent deep green ────────────
        gc.setFill(Color.color(0.02, 0.12, 0.02, 0.72));
        gc.fillRect(0, 0, W, H);

        // Subtle radial light shaft from top-centre (sun through canopy)
        for (int i = 5; i >= 1; i--) {
            double shaftW = 280.0 * i;
            gc.setGlobalAlpha(0.025 / i);
            gc.setFill(Color.color(0.6, 1.0, 0.3));
            double[] sx = { W/2 - shaftW/2, W/2 + shaftW/2, W/2 + 60, W/2 - 60 };
            double[] sy = { 0, 0, H * 0.55, H * 0.55 };
            gc.fillPolygon(sx, sy, 4);
        }
        gc.setGlobalAlpha(1.0);

        // ── 2. Leaf confetti ───────────────────────────────────────────────────
        confetti.render(gc);

        // ── 3. Static scattered leaves in background ───────────────────────────
        gc.setGlobalAlpha(0.15 * ease);
        for (double[] lf : leaves) {
            gc.save();
            gc.translate(lf[0], lf[1]);
            gc.rotate(lf[2] + totalTime * 8);
            gc.setFill(Color.hsb(100 + lf[2] % 60, 0.75, 0.55));
            gc.fillOval(-7, -18, 14, 36);
            gc.restore();
        }
        gc.setGlobalAlpha(1.0);

        // ── 4. Hanging vines from top ─────────────────────────────────────────
        gc.setStroke(Color.color(0.15, 0.45, 0.10, 0.55));
        gc.setLineWidth(3.0);
        gc.setLineCap(StrokeLineCap.ROUND);
        double[] vineX = { W * 0.08, W * 0.22, W * 0.78, W * 0.92 };
        double[] vineH = { 180, 120, 140, 190 };
        for (int v = 0; v < vineX.length; v++) {
            double vx = vineX[v], vh = vineH[v];
            double sway = Math.sin(totalTime * 0.8 + v) * 12;
            gc.beginPath();
            gc.moveTo(vx, 0);
            gc.bezierCurveTo(vx + sway, vh * 0.4, vx - sway, vh * 0.7, vx + sway * 0.5, vh);
            gc.stroke();
            // Leaf at vine tip
            gc.save();
            gc.translate(vx + sway * 0.5, vh);
            gc.rotate(30 + sway * 2);
            gc.setFill(Color.color(0.18, 0.58, 0.12, 0.65));
            gc.fillOval(-10, -22, 20, 44);
            gc.restore();
        }

        // ── 5. Title: "LEVEL COMPLETE" — hand-painted feel ────────────────────
        double titleY = H * 0.28 - (1.0 - ease) * 70;
        gc.setGlobalAlpha(ease);

        // Each letter drawn with a warm jungle gold + green shadow
        String title = "LEVEL COMPLETE";
        Font titleFont = Font.font("Georgia", FontWeight.BOLD, 74);
        gc.setFont(titleFont);
        gc.setTextAlign(TextAlignment.CENTER);

        // Shadow (dark green, offset)
        gc.setFill(Color.color(0.05, 0.25, 0.05, 0.85));
        gc.fillText(title, W / 2 + 4, titleY + 6);

        // Outer glow pass
        gc.setFill(Color.color(0.2, 0.7, 0.1, 0.30));
        for (int d = 6; d >= 2; d -= 2) {
            gc.fillText(title, W / 2, titleY + d * 0.5);
        }

        // Main text — warm golden-green gradient approximated with two passes
        gc.setFill(Color.web("#A8E63D")); // bright lime-gold
        gc.fillText(title, W / 2, titleY);

        // Highlight pass (lighter top strip)
        gc.setFill(Color.color(1.0, 1.0, 0.6, 0.40));
        gc.fillText(title, W / 2, titleY - 2);

        // Star decorations either side
        Font starFont = Font.font("Monospace", FontWeight.BOLD, 32);
        gc.setFont(starFont);
        double starPulse = 0.75 + 0.25 * Math.sin(totalTime * 3.5);
        gc.setGlobalAlpha(ease * starPulse);
        gc.setFill(Color.web(Constants.COLOR_YELLOW));
        gc.fillText("✦", W / 2 - 390, titleY);
        gc.fillText("✦", W / 2 + 390, titleY);

        gc.setGlobalAlpha(1.0);

        // ── 6. Wood-plank stats board ─────────────────────────────────────────
        double boardW = 500, boardH = 148;
        double boardX = (W - boardW) / 2;
        double boardY = H * 0.40 + (1.0 - ease) * 40;
        gc.setGlobalAlpha(ease);

        // Board shadow
        gc.setFill(Color.color(0, 0, 0, 0.35));
        gc.fillRoundRect(boardX + 6, boardY + 8, boardW, boardH, 14, 14);

        // Wood planks (layered brown rectangles)
        Color woodDark = Color.color(0.28, 0.16, 0.06, 0.88);
        Color woodMid  = Color.color(0.38, 0.22, 0.09, 0.88);
        gc.setFill(woodDark);
        gc.fillRoundRect(boardX, boardY, boardW, boardH, 14, 14);
        // Plank grain lines
        gc.setFill(woodMid);
        double plankH = boardH / 3.0;
        for (int p = 0; p < 3; p++) {
            gc.fillRoundRect(boardX + 2, boardY + 2 + p * plankH, boardW - 4, plankH - 2, 4, 4);
        }
        // Grain highlight
        gc.setStroke(Color.color(0.6, 0.42, 0.18, 0.18));
        gc.setLineWidth(1.0);
        for (int g = 0; g < 6; g++) {
            gc.strokeLine(boardX + 8, boardY + 16 + g * 22, boardX + boardW - 8, boardY + 18 + g * 22);
        }
        // Board border — mossy green
        gc.setStroke(Color.color(0.20, 0.55, 0.12, 0.80));
        gc.setLineWidth(3.0);
        gc.strokeRoundRect(boardX, boardY, boardW, boardH, 14, 14);
        // Nail dots at corners
        gc.setFill(Color.color(0.5, 0.5, 0.5, 0.70));
        double[] nailsX = {boardX + 14, boardX + boardW - 14, boardX + 14, boardX + boardW - 14};
        double[] nailsY = {boardY + 14, boardY + 14, boardY + boardH - 14, boardY + boardH - 14};
        for (int n = 0; n < 4; n++) gc.fillOval(nailsX[n] - 4, nailsY[n] - 4, 8, 8);

        // Stats on the board
        ScoreManager sm = ScoreManager.getInstance();
        double colW = boardW / 3;
        drawStat(gc, boardX + colW * 0.5, boardY + 52,
                 "COINS",   String.valueOf(sm.getSessionCoins()), "#FFD700");
        drawStat(gc, boardX + colW * 1.5, boardY + 52,
                 "ATTEMPT", "#" + sm.getCurrentAttempts(), "#A8E63D");
        drawStat(gc, boardX + colW * 2.5, boardY + 52,
                 "CLEARED", "100%", "#FF8C42");

        gc.setGlobalAlpha(1.0);

        // ── 7. Congratulations line ───────────────────────────────────────────
        double pulse = 0.72 + 0.28 * Math.sin(totalTime * 2.6);
        gc.setGlobalAlpha(ease * pulse);
        gc.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.web("#C8FF80"));
        gc.fillText("🌿  You conquered the jungle!  🌿", W / 2, H * 0.635);
        gc.setGlobalAlpha(1.0);

        // ── 8. Carved-wood buttons ────────────────────────────────────────────
        gc.setGlobalAlpha(ease);
        drawWoodButton(gc, BTN_AGAIN_X, BTN_Y, BTN_W, BTN_H,
                       "PLAY AGAIN", "#A8E63D", totalTime, true);
        drawWoodButton(gc, BTN_MENU_X,  BTN_Y, BTN_W, BTN_H,
                       "MAIN MENU",  "#FF8C42", totalTime, false);
        gc.setGlobalAlpha(1.0);

        gc.restore();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void drawStat(GraphicsContext gc, double cx, double y,
                          String label, String value, String colHex) {
        gc.setFont(Font.font("Monospace", 13));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.color(0.85, 0.95, 0.70, 0.60));
        gc.fillText(label, cx, y);
        gc.setFont(Font.font("Georgia", FontWeight.BOLD, 30));
        gc.setFill(Color.web(colHex));
        gc.fillText(value, cx, y + 36);
    }

    /** Carved wooden sign button with mossy border and chiselled text. */
    private void drawWoodButton(GraphicsContext gc, double x, double y, double w, double h,
                                String label, String colHex, double time, boolean primary) {
        // Button shadow
        gc.setFill(Color.color(0, 0, 0, 0.30));
        gc.fillRoundRect(x + 4, y + 5, w, h, 10, 10);

        // Wood fill
        gc.setFill(Color.color(0.30, 0.17, 0.07, 0.90));
        gc.fillRoundRect(x, y, w, h, 10, 10);

        // Grain lines
        gc.setStroke(Color.color(0.48, 0.30, 0.12, 0.22));
        gc.setLineWidth(1.0);
        for (int g = 0; g < 4; g++) {
            gc.strokeLine(x + 4, y + 8 + g * 10, x + w - 4, y + 9 + g * 10);
        }

        // Glowing mossy border
        double borderAlpha = primary ? 0.60 + 0.40 * Math.sin(time * 4) : 0.45;
        gc.setStroke(Color.web(colHex, borderAlpha));
        gc.setLineWidth(2.5);
        gc.strokeRoundRect(x, y, w, h, 10, 10);

        // Label text — chiselled look (dark shadow then bright)
        gc.setFont(Font.font("Georgia", FontWeight.BOLD, 17));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.color(0.0, 0.0, 0.0, 0.55));
        gc.fillText(label, x + w / 2 + 1, y + h / 2 + 7);
        gc.setFill(Color.web(colHex));
        gc.fillText(label, x + w / 2, y + h / 2 + 6);
    }

    public boolean isPlayAgainClicked(double mx, double my) {
        return mx >= BTN_AGAIN_X && mx <= BTN_AGAIN_X + BTN_W
            && my >= BTN_Y       && my <= BTN_Y + BTN_H;
    }

    public boolean isMenuClicked(double mx, double my) {
        return mx >= BTN_MENU_X && mx <= BTN_MENU_X + BTN_W
            && my >= BTN_Y      && my <= BTN_Y + BTN_H;
    }
}
