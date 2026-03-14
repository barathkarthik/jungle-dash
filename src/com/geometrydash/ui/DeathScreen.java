package com.geometrydash.ui;

import com.geometrydash.interfaces.Animatable;
import com.geometrydash.interfaces.Renderable;
import com.geometrydash.score.ScoreManager;
import com.geometrydash.utils.AnimationFrame;
import com.geometrydash.utils.Constants;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * OOP Concept: Encapsulation + Abstraction via Renderable/Animatable.
 * DeathScreen slides in from below when the player dies.
 * It renders as a translucent dark panel over the frozen game world.
 *
 * Buttons are hit-tested manually (canvas has no native button widgets).
 */
public class DeathScreen implements Renderable, Animatable {

    private static final double W  = Constants.WINDOW_WIDTH;
    private static final double H  = Constants.WINDOW_HEIGHT;

    // Panel dimensions
    private static final double PANEL_W = 520;
    private static final double PANEL_H = 360;
    private static final double PANEL_X = (W - PANEL_W) / 2;
    private static final double PANEL_Y = (H - PANEL_H) / 2;

    // Button rects  [x, y, w, h]
    private static final double[] BTN_RETRY = { PANEL_X + 60,  PANEL_Y + PANEL_H - 80, 160, 48 };
    private static final double[] BTN_MENU  = { PANEL_X + 300, PANEL_Y + PANEL_H - 80, 160, 48 };

    private double slideProgress;  // 0=hidden → 1=fully visible (eased)
    private double totalTime;
    private double percent;
    private boolean visible;

    private Font fontTitle, fontBig, fontMed, fontSmall;

    public DeathScreen() {
        fontTitle = Font.font("Monospace", FontWeight.BOLD, 14);
        fontBig   = Font.font("Monospace", FontWeight.BOLD, 72);
        fontMed   = Font.font("Monospace", FontWeight.BOLD, 22);
        fontSmall = Font.font("Monospace", 16);
        visible   = false;
    }

    /** Show the death screen for the given completion percent. */
    public void show(double percent) {
        this.percent       = percent;
        this.slideProgress = 0;
        this.totalTime     = 0;
        this.visible       = true;
    }

    public void hide() { visible = false; }
    public boolean isVisible() { return visible; }

    @Override
    public void update(double dt) {
        if (!visible) return;
        totalTime     += dt;
        slideProgress  = Math.min(1.0, slideProgress + dt * 3.5);
    }

    @Override
    public void reset() { visible = false; slideProgress = 0; }

    @Override
    public void render(GraphicsContext gc) {
        if (!visible) return;

        double ease = AnimationFrame.easeOut(slideProgress);

        gc.save();

        // Full-screen dark overlay (fade in)
        gc.setFill(Color.color(0, 0, 0.05, 0.65 * ease));
        gc.fillRect(0, 0, W, H);

        // Panel — slides up from below screen
        double panelY = PANEL_Y + (1.0 - ease) * 200;

        // Panel shadow
        gc.setFill(Color.color(0, 0, 0.05, 0.7));
        gc.fillRoundRect(PANEL_X + 6, panelY + 6, PANEL_W, PANEL_H, 16, 16);

        // Panel body
        gc.setFill(Color.color(0.05, 0.02, 0.14, 0.96));
        gc.fillRoundRect(PANEL_X, panelY, PANEL_W, PANEL_H, 16, 16);

        // Panel border — magenta glow
        gc.setStroke(Color.web(Constants.COLOR_MAGENTA, 0.7));
        gc.setLineWidth(2.0);
        gc.strokeRoundRect(PANEL_X, panelY, PANEL_W, PANEL_H, 16, 16);

        // Inner accent line top
        gc.setStroke(Color.web(Constants.COLOR_MAGENTA, 0.25));
        gc.setLineWidth(1.0);
        gc.strokeLine(PANEL_X + 20, panelY + 48, PANEL_X + PANEL_W - 20, panelY + 48);

        // ── "YOU DIED" label ──────────────────────────────────────────────────
        gc.setFont(fontTitle);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.web(Constants.COLOR_MAGENTA, 0.7));
        gc.fillText("— YOU DIED —", PANEL_X + PANEL_W / 2, panelY + 34);

        // ── Big percent ───────────────────────────────────────────────────────
        gc.setFont(fontBig);
        gc.setFill(Color.web(Constants.COLOR_MAGENTA));
        gc.fillText(String.format("%.0f%%", percent),
                    PANEL_X + PANEL_W / 2, panelY + 130);

        // Percent label
        gc.setFont(fontSmall);
        gc.setFill(Color.web(Constants.COLOR_WHITE, 0.5));
        gc.fillText("REACHED", PANEL_X + PANEL_W / 2, panelY + 155);

        // ── Stats ─────────────────────────────────────────────────────────────
        ScoreManager sm = ScoreManager.getInstance();
        double best   = sm.getBestPercent(sm.getCurrentAttempts() > 0 ? getCurrentLevelName() : "");

        gc.setFont(fontMed);
        double statY = panelY + 200;

        // Attempts
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFill(Color.web(Constants.COLOR_WHITE, 0.5));
        gc.fillText("ATTEMPT", PANEL_X + 60, statY);
        gc.setFill(Color.web(Constants.COLOR_CYAN));
        gc.fillText("#" + sm.getCurrentAttempts(), PANEL_X + 60, statY + 26);

        // Best
        gc.setTextAlign(TextAlignment.RIGHT);
        gc.setFill(Color.web(Constants.COLOR_WHITE, 0.5));
        gc.fillText("BEST", PANEL_X + PANEL_W - 60, statY);
        gc.setFill(Color.web(Constants.COLOR_CYAN));
        gc.fillText(String.format("%.0f%%", sm.getBestPercent(getCurrentLevelName())),
                    PANEL_X + PANEL_W - 60, statY + 26);

        // ── Buttons ───────────────────────────────────────────────────────────
        double btnY = panelY + PANEL_H - 80 - PANEL_Y + panelY; // relative to sliding panel
        // Recalculate button positions relative to sliding panel
        double retryX = PANEL_X + 60;
        double menuX  = PANEL_X + 300;
        double btnH   = 48;
        double btnW   = 160;
        double buttonY = panelY + PANEL_H - 80;

        drawButton(gc, retryX, buttonY, btnW, btnH,
                   "RETRY", Constants.COLOR_CYAN, totalTime, true);
        drawButton(gc, menuX,  buttonY, btnW, btnH,
                   "MENU",  Constants.COLOR_MAGENTA, totalTime, false);

        gc.restore();
    }

    private void drawButton(GraphicsContext gc, double x, double y, double w, double h,
                            String label, String colHex, double time, boolean primary) {
        // Background
        gc.setFill(Color.web(colHex, primary ? 0.18 : 0.10));
        gc.fillRoundRect(x, y, w, h, 8, 8);
        // Border
        double pulse = primary ? 0.6 + 0.4 * Math.sin(time * 4) : 0.4;
        gc.setStroke(Color.web(colHex, pulse));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(x, y, w, h, 8, 8);
        // Label
        gc.setFont(Font.font("Monospace", FontWeight.BOLD, 16));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.web(colHex));
        gc.fillText(label, x + w / 2, y + h / 2 + 6);
    }

    /**
     * Check if RETRY was clicked. Uses static panel coords (close enough for gameplay).
     */
    public boolean isRetryClicked(double mx, double my) {
        return mx >= BTN_RETRY[0] && mx <= BTN_RETRY[0] + BTN_RETRY[2]
            && my >= BTN_RETRY[1] && my <= BTN_RETRY[1] + BTN_RETRY[3];
    }

    public boolean isMenuClicked(double mx, double my) {
        return mx >= BTN_MENU[0] && mx <= BTN_MENU[0] + BTN_MENU[2]
            && my >= BTN_MENU[1] && my <= BTN_MENU[1] + BTN_MENU[3];
    }

    private String getCurrentLevelName() {
        // Best effort — ScoreManager tracks level name internally
        com.geometrydash.engine.GameEngine eng = com.geometrydash.engine.GameEngine.getInstance();
        if (eng.getCurrentLevel() != null) return eng.getCurrentLevel().getName();
        return "";
    }
}
