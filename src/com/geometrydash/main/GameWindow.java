package com.geometrydash.main;

import com.geometrydash.ui.GameScreen;
import com.geometrydash.ui.MenuScreen;
import com.geometrydash.utils.Constants;
import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

/**
 * OOP Concept: Encapsulation — GameWindow owns the JavaFX Stage and all
 * screen-management logic.  Main.java stays thin.
 *
 * Manages transitions between MenuScreen and GameScreen by swapping scenes.
 * A dedicated render AnimationTimer drives the per-frame draw of whatever
 * screen is currently active.
 */
public class GameWindow {

    private final Stage   stage;
    private GameScreen    activeGameScreen;
    private AnimationTimer renderTimer;
    private long           lastRenderTime;

    // Menu screen (persistent — we reuse it)
    private final MenuScreen menuScreen;
    private Canvas           menuCanvas;
    private Scene            menuScene;

    public GameWindow(Stage stage) {
        this.stage      = stage;
        this.menuScreen = new MenuScreen();
        buildMenuScene();
        showMenu();
    }

    // ── Menu ──────────────────────────────────────────────────────────────────

    private void buildMenuScene() {
        menuCanvas = new Canvas(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);
        StackPane root = new StackPane(menuCanvas);
        root.setStyle("-fx-background-color: #0B0B1E;");
        menuScene  = new Scene(root, Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);
        menuScene.setFill(Color.web(Constants.COLOR_BG));

        // Mouse input for menu
        menuScene.setOnMousePressed(menuScreen::handleClick);

        // Listen for "play" selection
        menuScreen.setListener((levelFile, characterType) ->
                showGame(levelFile, characterType));
    }

    public void showMenu() {
        stopRenderTimer();
        stage.setScene(menuScene);

        // Animate menu
        lastRenderTime = System.nanoTime();
        renderTimer = new AnimationTimer() {
            @Override public void handle(long now) {
                double dt = Math.min((now - lastRenderTime) / 1_000_000_000.0, 0.05);
                lastRenderTime = now;
                menuScreen.update(dt);
                menuScreen.render(menuCanvas.getGraphicsContext2D());
            }
        };
        renderTimer.start();
        stage.show();
    }

    // ── Game ──────────────────────────────────────────────────────────────────

    public void showGame(String levelFile, String characterType) {
        stopRenderTimer();

        // Build game scene
        StackPane gameRoot = new StackPane();
        gameRoot.setStyle("-fx-background-color: #0B0B1E;");
        Scene gameScene = new Scene(gameRoot, Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);
        gameScene.setFill(Color.web(Constants.COLOR_BG));

        activeGameScreen = new GameScreen(gameScene, levelFile, characterType);
        gameRoot.getChildren().add(activeGameScreen.getCanvas());

        activeGameScreen.setNavigationListener(() -> showMenu());

        stage.setScene(gameScene);
        activeGameScreen.start();

        // Render timer — separate from the logic GameLoop
        lastRenderTime = System.nanoTime();
        renderTimer = new AnimationTimer() {
            @Override public void handle(long now) {
                double dt = Math.min((now - lastRenderTime) / 1_000_000_000.0, 0.05);
                lastRenderTime = now;
                activeGameScreen.renderFrame(dt);
            }
        };
        renderTimer.start();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void stopRenderTimer() {
        if (renderTimer != null) { renderTimer.stop(); renderTimer = null; }
        if (activeGameScreen != null) { activeGameScreen.stop(); activeGameScreen = null; }
    }
}
