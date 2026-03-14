package com.geometrydash.engine;

import com.geometrydash.entities.Player;
import com.geometrydash.audio.SoundManager;
import com.geometrydash.utils.ParticleSystem;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;

/**
 * OOP Concept: Encapsulation — input binding logic is isolated here.
 * OOP Concept: Single Responsibility — this class only maps raw input events
 *              to game actions.  It knows nothing about rendering or game state.
 *
 * Attaches keyboard and mouse press handlers to the JavaFX Scene.
 * SPACE or LEFT-CLICK → jump/double-jump.
 * ESCAPE → pause (delegated to GameEngine).
 */
public class InputHandler {

    private Player         player;
    private GameEngine     engine;
    private ParticleSystem particles;
    private boolean        enabled;
    private boolean        jumpHeld = false;

    /** Attach input listeners to the given scene. */
    public InputHandler(Scene scene, Player player,
                        GameEngine engine, ParticleSystem particles) {
        this.player    = player;
        this.engine    = engine;
        this.particles = particles;
        this.enabled   = true;
        register(scene);
    }

    private void register(Scene scene) {
        scene.setOnKeyPressed(e -> {
            if (!enabled) return;
            if (e.getCode() == KeyCode.SPACE || e.getCode() == KeyCode.UP) {
                jumpHeld = true;
                handleJump();
            } else if (e.getCode() == KeyCode.ESCAPE) {
                engine.togglePause();
            }
        });
        scene.setOnKeyReleased(e -> {
            if (e.getCode() == KeyCode.SPACE || e.getCode() == KeyCode.UP) {
                jumpHeld = false;
            }
        });
        // Mouse press/release are handled by GameScreen, which also calls
        // setJumpHeld() so continuous jumping works with mouse too.
    }

    /** Called by GameScreen on mouse press when no overlay is active. */
    public void handleJump() {
        if (engine.getState() != GameEngine.GameState.PLAYING) return;
        // Always fetch the CURRENT player from the engine so that post-retry
        // jumps work correctly (engine.restart() creates a fresh Player object).
        com.geometrydash.entities.Player current = engine.getPlayer();
        if (current == null) return;
        current.jump();
        SoundManager.getInstance().playJump();
        particles.emitJump(
            current.getX() + current.getWidth() / 2,
            current.getY() + current.getHeight()
        );
    }

    /** Enable or disable input processing (e.g. during death screen). */
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public boolean isEnabled()              { return enabled; }

    /** Track mouse button hold state (called by GameScreen on press/release). */
    public void setJumpHeld(boolean held)   { this.jumpHeld = held; }
    public boolean isJumpHeld()             { return jumpHeld; }

    /** Swap to a different player reference (e.g. character changed). */
    public void setPlayer(Player player)    { this.player = player; }
}
