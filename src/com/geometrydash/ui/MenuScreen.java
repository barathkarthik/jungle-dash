package com.geometrydash.ui;

import com.geometrydash.interfaces.Animatable;
import com.geometrydash.interfaces.Renderable;
import com.geometrydash.score.ScoreManager;
import com.geometrydash.utils.Constants;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.util.Random;

/**
 * OOP Concept: Encapsulation + Renderable/Animatable abstraction.
 * MenuScreen is a fully canvas-drawn main menu with a bright jungle forest theme.
 * No FXML — every pixel is drawn via GraphicsContext.
 *
 * Layout (top to bottom):
 *   Sky gradient + sun + clouds
 *   Floating leaves (background ambience)
 *   Tree silhouettes
 *   "JUNGLE DASH" title
 *   Character selection row (Monkey / Parrot / Frog)
 *   Level selection buttons (EASY / MEDIUM / HARD)
 *   PLAY button (pulsing)
 *   Grass ground strip
 */
public class MenuScreen implements Renderable, Animatable {

    private static final double W = Constants.WINDOW_WIDTH;
    private static final double H = Constants.WINDOW_HEIGHT;

    // ── Layout constants ──────────────────────────────────────────────────────
    private static final double TITLE_Y      = 148;
    private static final double CHAR_Y       = 245;
    private static final double LEVEL_Y      = 398;
    private static final double LEVEL_BTN_W  = 220;
    private static final double LEVEL_BTN_H  = 90;
    private static final double LEVEL_GAP    = 30;
    private static final double LEVEL_TOTAL  = 3 * LEVEL_BTN_W + 2 * LEVEL_GAP;
    private static final double LEVEL_START  = (W - LEVEL_TOTAL) / 2;
    private static final double PLAY_BTN_Y   = 536;
    private static final double PLAY_BTN_W   = 220;
    private static final double PLAY_BTN_H   = 56;

    // ── State ─────────────────────────────────────────────────────────────────
    private final CharacterSelect charSelect = new CharacterSelect();
    private int    selectedLevel = 0;   // 0=EASY 1=MEDIUM 2=HARD
    private double totalTime     = 0;

    // ── Floating leaves ───────────────────────────────────────────────────────
    private static final int LEAF_COUNT = 90;
    private final double[] leafX, leafY, leafAngle, leafSize, leafHue, leafSpeed;

    // ── Background tree silhouettes (static, just for menu) ───────────────────
    private static final int TREE_COUNT = 10;
    private final double[] treeX, treeH, treeR;

    // ── Listener for play action ──────────────────────────────────────────────
    public interface MenuListener {
        void onPlay(String levelFile, String characterType);
    }
    private MenuListener listener;

    private static final String[] LEVEL_NAMES  = { "EASY",   "MEDIUM", "HARD"   };
    private static final String[] LEVEL_FILES  = {
        Constants.LEVEL_EASY, Constants.LEVEL_MEDIUM, Constants.LEVEL_HARD
    };
    private static final String[] LEVEL_LABELS = { "EASY",   "MEDIUM", "HARD"   };
    private static final String[] LEVEL_COLORS = { "#39FF14", "#FFD700", "#FF4500" };

    // Fonts
    private final Font fontTitle, fontSub, fontBig, fontMed, fontSmall, fontTiny;

    public MenuScreen() {
        fontTitle = Font.font("Monospace", FontWeight.BOLD, 76);
        fontSub   = Font.font("Monospace", 18);
        fontBig   = Font.font("Monospace", FontWeight.BOLD, 24);
        fontMed   = Font.font("Monospace", FontWeight.BOLD, 18);
        fontSmall = Font.font("Monospace", FontWeight.BOLD, 13);
        fontTiny  = Font.font("Monospace", 11);

        Random rng = new Random(77L);

        // Floating leaves
        leafX     = new double[LEAF_COUNT];
        leafY     = new double[LEAF_COUNT];
        leafAngle = new double[LEAF_COUNT];
        leafSize  = new double[LEAF_COUNT];
        leafHue   = new double[LEAF_COUNT];
        leafSpeed = new double[LEAF_COUNT];
        for (int i = 0; i < LEAF_COUNT; i++) {
            leafX[i]     = rng.nextDouble() * W;
            leafY[i]     = rng.nextDouble() * H * 0.85;
            leafAngle[i] = rng.nextDouble() * 360;
            leafSize[i]  = 5 + rng.nextDouble() * 11;
            leafHue[i]   = 80 + rng.nextDouble() * 80;   // greens and yellow-greens
            leafSpeed[i] = 0.4 + rng.nextDouble() * 0.8;
        }

        // Background trees
        treeX = new double[TREE_COUNT];
        treeH = new double[TREE_COUNT];
        treeR = new double[TREE_COUNT];
        double spacing = W / (TREE_COUNT - 1);
        for (int i = 0; i < TREE_COUNT; i++) {
            treeX[i] = spacing * i + rng.nextDouble() * spacing * 0.3 - spacing * 0.15;
            treeH[i] = 130 + rng.nextDouble() * 180;
            treeR[i] = 55 + rng.nextDouble() * 80;
        }
    }

    public void setListener(MenuListener l) { this.listener = l; }

    // ── Animatable ────────────────────────────────────────────────────────────
    @Override
    public void update(double dt) {
        totalTime += dt;
        charSelect.update(dt);

        // Drift leaves gently
        for (int i = 0; i < LEAF_COUNT; i++) {
            leafY[i]     += leafSpeed[i] * 18 * dt;
            leafX[i]     += Math.sin(totalTime * leafSpeed[i] + i) * 12 * dt;
            leafAngle[i] += leafSpeed[i] * 45 * dt;
            if (leafY[i] > H * 0.90) {
                leafY[i] = -15;
                leafX[i] = Math.random() * W;
            }
        }
    }

    @Override
    public void reset() { totalTime = 0; }

    // ── Render ────────────────────────────────────────────────────────────────
    @Override
    public void render(GraphicsContext gc) {
        renderSky(gc);
        renderLeaves(gc);
        renderTrees(gc);
        renderGround(gc);
        renderTitle(gc);
        renderCharacterSection(gc);
        renderLevelButtons(gc);
        renderPlayButton(gc);
        renderFooter(gc);
    }

    // ── Sky ───────────────────────────────────────────────────────────────────

    private void renderSky(GraphicsContext gc) {
        LinearGradient sky = new LinearGradient(
            0, 0, 0, H * 0.78, false, CycleMethod.NO_CYCLE,
            new Stop(0.00, Color.web("#1E6FA8")),
            new Stop(0.45, Color.web("#6DBDE8")),
            new Stop(0.82, Color.web("#B8E4F5")),
            new Stop(1.00, Color.web("#FFF5BB"))
        );
        gc.setFill(sky);
        gc.fillRect(0, 0, W, H);

        // Sun
        double sunX = W * 0.80, sunY = H * 0.13;
        double glow = 0.5 + 0.5 * Math.sin(totalTime * 1.4);
        gc.setFill(Color.color(1.0, 0.95, 0.45, 0.06 + 0.03 * glow));
        for (int i = 0; i < 9; i++) {
            double a = i * Math.PI / 4.5 + totalTime * 0.15;
            double len = 85 + 25 * glow;
            gc.fillPolygon(
                new double[]{ sunX, sunX + Math.cos(a - 0.10) * len, sunX + Math.cos(a + 0.10) * len },
                new double[]{ sunY, sunY + Math.sin(a - 0.10) * len, sunY + Math.sin(a + 0.10) * len }, 3);
        }
        gc.setFill(Color.color(1.0, 0.96, 0.55, 0.20));
        gc.fillOval(sunX - 38, sunY - 38, 76, 76);
        gc.setFill(Color.color(1.0, 0.99, 0.72));
        gc.fillOval(sunX - 26, sunY - 26, 52, 52);
        gc.setFill(Color.color(1.0, 1.0, 0.9));
        gc.fillOval(sunX - 16, sunY - 16, 32, 32);

        // Clouds
        double[][] clouds = {
            { W * 0.12, H * 0.10, 105, 40 },
            { W * 0.37, H * 0.07, 140, 50 },
            { W * 0.58, H * 0.14, 82, 30 },
        };
        for (double[] c : clouds) {
            double cw = c[2], ch = c[3];
            gc.setFill(Color.color(1.0, 1.0, 1.0, 0.80));
            gc.fillOval(c[0] - cw * 0.50, c[1] - ch * 0.50, cw, ch);
            gc.fillOval(c[0] - cw * 0.28, c[1] - ch * 0.78, cw * 0.60, ch * 0.70);
            gc.fillOval(c[0] + cw * 0.12, c[1] - ch * 0.68, cw * 0.55, ch * 0.65);
        }
    }

    // ── Floating leaves ───────────────────────────────────────────────────────

    private void renderLeaves(GraphicsContext gc) {
        for (int i = 0; i < LEAF_COUNT; i++) {
            double alpha = 0.25 + 0.20 * Math.abs(Math.sin(totalTime * leafSpeed[i] * 0.9 + i * 0.5));
            gc.save();
            gc.setGlobalAlpha(alpha);
            gc.setFill(Color.hsb(leafHue[i] + Math.sin(totalTime + i) * 12, 0.80, 0.75));
            gc.translate(leafX[i], leafY[i]);
            gc.rotate(leafAngle[i]);
            double s = leafSize[i];
            gc.fillOval(-s * 0.28, -s * 0.55, s * 0.56, s * 1.10);  // narrow leaf ellipse
            gc.restore();
        }
    }

    // ── Tree silhouettes ──────────────────────────────────────────────────────

    private void renderTrees(GraphicsContext gc) {
        double groundY = H * 0.82;
        for (int i = 0; i < TREE_COUNT; i++) {
            double tx = treeX[i];
            double ty = groundY - treeH[i];
            double r  = treeR[i];
            double sway = Math.sin(totalTime * 0.6 + i * 0.9) * 3.5;

            // Trunk
            gc.setFill(Color.web("#4E2B0F", 0.60));
            gc.fillRect(tx - treeH[i] * 0.065, ty + r * 0.4, treeH[i] * 0.13, treeH[i]);

            // Canopy layers (dark silhouette with slight green tint)
            gc.setFill(Color.web("#145214", 0.70));
            gc.fillOval(tx - r + sway, ty, r * 2, r * 1.80);
            gc.setFill(Color.web("#1B6B1B", 0.55));
            gc.fillOval(tx - r * 0.85 + sway * 1.2, ty - r * 0.50, r * 1.70, r * 1.40);
            gc.setFill(Color.web("#2E8B2E", 0.38));
            gc.fillOval(tx - r * 0.55 + sway * 0.8, ty - r * 0.85, r * 1.10, r * 0.90);
        }
    }

    // ── Grass ground strip ────────────────────────────────────────────────────

    private void renderGround(GraphicsContext gc) {
        double gy = H * 0.82;
        LinearGradient grass = new LinearGradient(
            0, gy, 0, H, false, CycleMethod.NO_CYCLE,
            new Stop(0.00, Color.web("#33691E")),
            new Stop(0.30, Color.web("#2E7D32")),
            new Stop(1.00, Color.web("#1B2E14"))
        );
        gc.setFill(grass);
        gc.fillRect(0, gy, W, H - gy);

        // Grass-blade bumps
        int blades = 40;
        double step = W / blades;
        for (int i = 0; i <= blades + 1; i++) {
            double bx = i * step;
            double bump = 7 + 5 * Math.abs(Math.sin(i * 1.8 + totalTime * 0.4));
            gc.setFill(Color.web("#558B2F"));
            gc.fillOval(bx - step * 0.28, gy - bump, step * 0.55, bump * 1.5);
        }
        // Ground glow line
        gc.setStroke(Color.web("#8BC34A", 0.65));
        gc.setLineWidth(2.5);
        gc.strokeLine(0, gy, W, gy);
    }

    // ── Title ─────────────────────────────────────────────────────────────────

    private void renderTitle(GraphicsContext gc) {
        gc.setTextAlign(TextAlignment.CENTER);

        // Drop shadow / glow layers (dark brown for earthy feel)
        for (int g = 4; g >= 1; g--) {
            gc.setFont(fontTitle);
            gc.setFill(Color.web("#3A1A00", 0.08 * g));
            gc.fillText("JUNGLE DASH", W / 2 + g, TITLE_Y + g + 2);
            gc.fillText("JUNGLE DASH", W / 2 - g, TITLE_Y + g + 2);
        }
        // Green glow layers
        for (int g = 3; g >= 1; g--) {
            gc.setFont(fontTitle);
            gc.setFill(Color.web(Constants.COLOR_CYAN, 0.07 * g));
            gc.fillText("JUNGLE DASH", W / 2 + g, TITLE_Y + g);
            gc.fillText("JUNGLE DASH", W / 2 - g, TITLE_Y + g);
        }
        // Main title
        gc.setFont(fontTitle);
        gc.setFill(Color.web(Constants.COLOR_CYAN));
        gc.fillText("JUNGLE DASH", W / 2, TITLE_Y);

        // Leaf decoration underline (two arcs of dots)
        double pulse = 0.55 + 0.45 * Math.sin(totalTime * 2.5);
        gc.setStroke(Color.web("#8BC34A", 0.75 * pulse));
        gc.setLineWidth(2.5);
        gc.strokeLine(W / 2 - 360, TITLE_Y + 10, W / 2 + 360, TITLE_Y + 10);
        gc.setStroke(Color.web(Constants.COLOR_MAGENTA, 0.50 * pulse));
        gc.setLineWidth(1.0);
        gc.strokeLine(W / 2 - 360, TITLE_Y + 15, W / 2 + 360, TITLE_Y + 15);

        // Tagline
        gc.setFont(fontSub);
        gc.setFill(Color.web(Constants.COLOR_MAGENTA, 0.85));
        gc.fillText("LEAP. SWING. RULE THE JUNGLE.", W / 2, TITLE_Y + 38);
    }

    // ── Character section ─────────────────────────────────────────────────────

    private void renderCharacterSection(GraphicsContext gc) {
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(fontSmall);
        gc.setFill(Color.web("#A5D6A7", 0.75));
        gc.fillText("CHOOSE YOUR CHARACTER", W / 2, CHAR_Y - 12);
        charSelect.render(gc, W / 2, CHAR_Y);
    }

    // ── Level buttons ─────────────────────────────────────────────────────────

    private void renderLevelButtons(GraphicsContext gc) {
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(fontSmall);
        gc.setFill(Color.web("#A5D6A7", 0.65));
        gc.fillText("SELECT LEVEL", W / 2, LEVEL_Y - 14);

        ScoreManager sm = ScoreManager.getInstance();
        for (int i = 0; i < 3; i++) {
            double bx  = LEVEL_START + i * (LEVEL_BTN_W + LEVEL_GAP);
            boolean sel = (i == selectedLevel);
            String  col = LEVEL_COLORS[i];
            double pulse = sel ? 0.55 + 0.45 * Math.sin(totalTime * 3.5) : 0.22;

            // Box fill
            gc.setFill(Color.web(col, sel ? 0.18 : 0.07));
            gc.fillRoundRect(bx, LEVEL_Y, LEVEL_BTN_W, LEVEL_BTN_H, 12, 12);

            // Border
            gc.setStroke(Color.web(col, pulse));
            gc.setLineWidth(sel ? 2.5 : 1.0);
            gc.strokeRoundRect(bx, LEVEL_Y, LEVEL_BTN_W, LEVEL_BTN_H, 12, 12);

            // Label
            gc.setFont(fontBig);
            gc.setFill(Color.web(col));
            gc.fillText(LEVEL_LABELS[i], bx + LEVEL_BTN_W / 2, LEVEL_Y + 36);

            // Best % and attempts
            double best = sm.getBestPercent(LEVEL_NAMES[i]);
            int    att  = sm.getAttempts(LEVEL_NAMES[i]);
            gc.setFont(fontTiny);
            gc.setFill(Color.web(Constants.COLOR_WHITE, 0.45));
            gc.fillText(String.format("BEST %.0f%%  |  %d TRIES", best, att),
                        bx + LEVEL_BTN_W / 2, LEVEL_Y + 58);
        }
    }

    // ── PLAY button ───────────────────────────────────────────────────────────

    private void renderPlayButton(GraphicsContext gc) {
        double playX = (W - PLAY_BTN_W) / 2;
        double glow  = 0.55 + 0.45 * Math.sin(totalTime * 4.0);

        // Outer glow ring
        gc.setStroke(Color.web(Constants.COLOR_CYAN, glow * 0.35));
        gc.setLineWidth(6.0);
        gc.strokeRoundRect(playX - 4, PLAY_BTN_Y - 4, PLAY_BTN_W + 8, PLAY_BTN_H + 8, 14, 14);

        // Button fill
        gc.setFill(Color.web(Constants.COLOR_CYAN, 0.20));
        gc.fillRoundRect(playX, PLAY_BTN_Y, PLAY_BTN_W, PLAY_BTN_H, 10, 10);

        // Button border
        gc.setStroke(Color.web(Constants.COLOR_CYAN, glow));
        gc.setLineWidth(2.5);
        gc.strokeRoundRect(playX, PLAY_BTN_Y, PLAY_BTN_W, PLAY_BTN_H, 10, 10);

        // Label
        gc.setFont(Font.font("Monospace", FontWeight.BOLD, 26));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.web(Constants.COLOR_CYAN));
        gc.fillText("▶  PLAY", W / 2, PLAY_BTN_Y + PLAY_BTN_H / 2 + 9);
    }

    // ── Footer ────────────────────────────────────────────────────────────────

    private void renderFooter(GraphicsContext gc) {
        gc.setFont(fontTiny);
        gc.setFill(Color.web(Constants.COLOR_WHITE, 0.28));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("SPACE / CLICK to jump  •  ESC to pause  •  Double jump allowed",
                    W / 2, H - 20);
    }

    // ── Input handling ────────────────────────────────────────────────────────
    public void handleClick(MouseEvent e) {
        double mx = e.getX(), my = e.getY();

        charSelect.handleClick(mx, my, W / 2, CHAR_Y);

        for (int i = 0; i < 3; i++) {
            double bx = LEVEL_START + i * (LEVEL_BTN_W + LEVEL_GAP);
            if (mx >= bx && mx <= bx + LEVEL_BTN_W
                    && my >= LEVEL_Y && my <= LEVEL_Y + LEVEL_BTN_H) {
                selectedLevel = i;
            }
        }

        double playX = (W - PLAY_BTN_W) / 2;
        if (mx >= playX && mx <= playX + PLAY_BTN_W
                && my >= PLAY_BTN_Y && my <= PLAY_BTN_Y + PLAY_BTN_H) {
            if (listener != null) {
                listener.onPlay(LEVEL_FILES[selectedLevel], charSelect.getSelected());
            }
        }
    }

    public String getSelectedLevelFile() { return LEVEL_FILES[selectedLevel]; }
    public String getSelectedCharacter() { return charSelect.getSelected(); }
    public String getSelectedLevelName() { return LEVEL_NAMES[selectedLevel]; }
}
