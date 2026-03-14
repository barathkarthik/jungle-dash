package com.geometrydash.entities;

import com.geometrydash.utils.Constants;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * OOP Concept: Inheritance — extends GameObject.
 * OOP Concept: Encapsulation — velocity, jump state, trail are private.
 * OOP Concept: Polymorphism — render() draws differently based on characterType,
 *              so the same Player reference produces different visuals at runtime.
 *
 * The player sits at a FIXED screen X (PLAYER_X) while the world scrolls past.
 * Physics (gravity + jump) are applied by PhysicsEngine; Player holds the state.
 */
public class Player extends GameObject {

    // ── Physics state ─────────────────────────────────────────────────────────
    private double  velocityY;
    private boolean onGround;
    private int     jumpsUsed;      // 0 = can jump; 1 = used first; 2 = no jumps left
    private double  rotation;       // degrees, increases while airborne

    // ── Visual / expression state ─────────────────────────────────────────────
    /** "CUBE", "DIAMOND", or "CIRCLE" */
    private String characterType;

    /** 0=running, 1=jumping-up, 2=falling, 3=double-jumping, 4=landed */
    private int     expressionState = 0;

    /** Squash/stretch: 1.0 = normal. <1.0 = squashed, >1.0 = stretched. */
    private double  scaleX = 1.0, scaleY = 1.0;
    /** Timer counting down after landing impact for squash animation. */
    private double  landTimer  = 0;
    /** Timer counting down after jump for stretch animation. */
    private double  jumpTimer  = 0;

    // ── Jump animation flash ──────────────────────────────────────────────────
    private double jumpFlash;   // 0..1, decays after jump

    // ── Colourful trail ───────────────────────────────────────────────────────
    /** Trail: last N [cx, cy, alpha] of the player centre for the motion trail */
    private static final int TRAIL_LENGTH = 16;
    private final Deque<double[]> trail = new ArrayDeque<>();
    private double trailHue = 180.0;  // cycles through colours

    // ── Run cycle (subtle bob) ────────────────────────────────────────────────
    private double runTimer = 0;

    // ── Constructor ───────────────────────────────────────────────────────────
    public Player(String characterType) {
        super(Constants.PLAYER_X, Constants.PLAYER_Y,
              Constants.PLAYER_SIZE, Constants.PLAYER_SIZE);
        this.characterType = characterType;
        this.velocityY = 0;
        this.onGround  = true;
        this.jumpsUsed = 0;
        this.rotation  = 0;
        this.jumpFlash = 0;
    }

    // ── Public API ────────────────────────────────────────────────────────────
    public void jump() {
        if (jumpsUsed < Constants.MAX_JUMPS) {
            boolean isExtraJump = jumpsUsed > 0;  // double or triple jump
            velocityY = Constants.JUMP_VELOCITY;
            onGround  = false;
            jumpsUsed++;
            jumpFlash  = 1.0;
            jumpTimer  = 0.18;    // stretch upward briefly
            expressionState = isExtraJump ? 3 : 1;  // stars face on extra jumps
        }
    }

    public void land() {
        velocityY = 0;
        onGround  = true;
        jumpsUsed = 0;
        y         = Constants.GROUND_Y - Constants.PLAYER_SIZE;
        rotation  = snapRotation(rotation);
        landTimer = 0.14;         // squash on impact
        expressionState = 0;      // back to running face
    }

    @Override
    public void reset() {
        super.reset();
        x         = Constants.PLAYER_X;
        y         = Constants.PLAYER_Y;
        velocityY = 0;
        onGround  = true;
        jumpsUsed = 0;
        rotation  = 0;
        jumpFlash = 0;
        landTimer = 0;
        jumpTimer = 0;
        scaleX    = 1.0;
        scaleY    = 1.0;
        expressionState = 0;
        trail.clear();
    }

    // ── Update ────────────────────────────────────────────────────────────────
    @Override
    public void update(double dt) {
        runTimer  += dt;
        trailHue   = (trailHue + dt * 60) % 360;

        // Expression based on vertical velocity
        if (!onGround) {
            if (expressionState != 3) {   // don't override double-jump excitement
                expressionState = (velocityY < 0) ? 1 : 2;  // rising=excited, falling=worried
            }
        }

        // Squash/stretch animation
        if (landTimer > 0) {
            landTimer -= dt;
            double t = landTimer / 0.14;
            scaleX = 1.0 + 0.35 * t;      // wider on land
            scaleY = 1.0 - 0.30 * t;      // shorter on land
        } else if (jumpTimer > 0) {
            jumpTimer -= dt;
            double t = jumpTimer / 0.18;
            scaleX = 1.0 - 0.18 * t;      // narrower on jump
            scaleY = 1.0 + 0.30 * t;      // taller on jump
        } else {
            // Ease back to 1.0
            scaleX += (1.0 - scaleX) * dt * 14;
            scaleY += (1.0 - scaleY) * dt * 14;
        }

        // Rotation while airborne
        if (!onGround) {
            double rotSpeed = characterType.equals("PARROT")
                    ? Constants.ROTATION_SPEED * 1.4
                    : Constants.ROTATION_SPEED;
            rotation = (rotation + rotSpeed * dt) % 360.0;
        }

        jumpFlash = Math.max(0, jumpFlash - dt * 4.0);

        // Store trail point
        trail.addFirst(new double[]{ x + width / 2, y + height / 2, trailHue });
        if (trail.size() > TRAIL_LENGTH) trail.removeLast();
    }

    // ── Render ────────────────────────────────────────────────────────────────
    @Override
    public void render(GraphicsContext gc) {
        renderTrail(gc);

        gc.save();
        double cx = x + width / 2;
        double cy = y + height / 2;
        gc.translate(cx, cy);
        gc.rotate(rotation);
        gc.scale(scaleX, scaleY);    // squash/stretch

        switch (characterType) {
            case "PARROT" -> renderParrot(gc);
            case "FROG"   -> renderFrog(gc);
            default       -> renderMonkey(gc);   // covers "MONKEY" and any legacy type
        }

        gc.restore();

        // Jump flash ring
        if (jumpFlash > 0.01) {
            gc.save();
            gc.setGlobalAlpha(jumpFlash * 0.55);
            gc.setStroke(expressionState == 3
                    ? Color.web(Constants.COLOR_YELLOW)
                    : Color.web(Constants.COLOR_CYAN));
            gc.setLineWidth(2.5);
            double r = (width / 2 + 8) * (2.0 - jumpFlash);
            gc.strokeOval(cx - r, cy - r, r * 2, r * 2);
            gc.restore();
        }
    }

    // ── Private render helpers ────────────────────────────────────────────────

    /** Leaf-shaped rainbow trail — scattered colourful leaves floating behind the player. */
    private void renderTrail(GraphicsContext gc) {
        int i = 0;
        for (double[] pt : trail) {
            double frac  = 1.0 - (double) i / TRAIL_LENGTH;
            double alpha = frac * 0.55;
            double size  = width * frac * 0.82;
            double hue   = (pt[2] + i * 14) % 360;
            gc.save();
            gc.setGlobalAlpha(alpha);
            gc.setFill(Color.hsb(hue, 0.88, 0.96));
            gc.translate(pt[0], pt[1]);
            gc.rotate(i * 22.5 + pt[2] * 0.5);   // each leaf at different angle
            gc.fillOval(-size * 0.22, -size * 0.50, size * 0.44, size * 1.0);  // narrow leaf
            gc.restore();
            i++;
        }
    }

    /**
     * MONKEY — the default character. Warm brown body with big cartoon eyes,
     * expressive mouth, round ears, and a curling tail.
     * OOP Concept: Polymorphism — same render() call, completely different output.
     */
    private void renderMonkey(GraphicsContext gc) {
        double s = width / 2;

        // Soft glow
        gc.setGlobalAlpha(0.18);
        gc.setFill(Color.web(Constants.COLOR_CYAN));
        gc.fillOval(-s - 5, -s - 5, (s + 5) * 2, (s + 5) * 2);
        gc.setGlobalAlpha(1.0);

        // Curling tail (drawn before body so body covers the base)
        gc.setStroke(Color.web("#6D3B1E"));
        gc.setLineWidth(4.5);
        gc.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        gc.beginPath();
        gc.moveTo(s * 0.68, s * 0.20);
        gc.bezierCurveTo(s * 1.55, s * 0.80, s * 1.80, -s * 0.40, s * 1.10, -s * 0.65);
        gc.stroke();

        // Ears (behind body)
        gc.setFill(Color.web("#9B5533"));
        gc.fillOval(-s * 0.98, -s * 0.62, s * 0.55, s * 0.52);
        gc.fillOval( s * 0.43, -s * 0.62, s * 0.55, s * 0.52);
        // Inner ear
        gc.setFill(Color.web("#D4836A", 0.70));
        gc.fillOval(-s * 0.86, -s * 0.52, s * 0.30, s * 0.28);
        gc.fillOval( s * 0.56, -s * 0.52, s * 0.30, s * 0.28);

        // Body
        gc.setFill(Color.web("#7B4022"));
        gc.fillOval(-s * 0.90, -s * 0.90, s * 1.80, s * 1.80);

        // Lighter muzzle area (lower half of face)
        gc.setFill(Color.web("#C4784B"));
        gc.fillOval(-s * 0.53, -s * 0.08, s * 1.06, s * 0.78);

        // Face details
        drawMonkeyFace(gc, s);

        // Outline
        gc.setStroke(Color.web("#4A1E08", 0.55));
        gc.setLineWidth(1.5);
        gc.strokeOval(-s * 0.90, -s * 0.90, s * 1.80, s * 1.80);
    }

    private void drawMonkeyFace(GraphicsContext gc, double s) {
        double eyeY = -s * 0.30;
        double eyeR = s * 0.24;

        // Eye whites
        gc.setFill(Color.WHITE);
        gc.fillOval(-s * 0.54 - eyeR, eyeY - eyeR, eyeR * 2, eyeR * 2);
        gc.fillOval( s * 0.54 - eyeR, eyeY - eyeR, eyeR * 2, eyeR * 2);

        // Pupils (shift with expression)
        double pupilR = eyeR * 0.58;
        double pox = 0, poy = 0;
        switch (expressionState) {
            case 1 -> poy = -eyeR * 0.28;
            case 2 -> poy =  eyeR * 0.30;
            case 3 -> { pox = eyeR * 0.22; poy = -eyeR * 0.32; }
        }
        gc.setFill(Color.web("#1A0800"));
        gc.fillOval(-s * 0.54 - pupilR + pox, eyeY - pupilR + poy, pupilR * 2, pupilR * 2);
        gc.fillOval( s * 0.54 - pupilR + pox, eyeY - pupilR + poy, pupilR * 2, pupilR * 2);

        // Specular dot
        gc.setFill(Color.WHITE);
        double sh = pupilR * 0.40;
        gc.fillOval(-s * 0.54 - sh * 0.5 + pox * 0.5, eyeY - sh * 0.5 + poy * 0.5, sh, sh);
        gc.fillOval( s * 0.54 - sh * 0.5 + pox * 0.5, eyeY - sh * 0.5 + poy * 0.5, sh, sh);

        // Nostrils
        gc.setFill(Color.web("#4A1E08", 0.55));
        gc.fillOval(-s * 0.15, s * 0.08, s * 0.13, s * 0.11);
        gc.fillOval( s * 0.02, s * 0.08, s * 0.13, s * 0.11);

        // Mouth
        double mouthY = s * 0.40;
        gc.setStroke(Color.web("#4A1E08"));
        gc.setLineWidth(2.2);
        gc.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        switch (expressionState) {
            case 0 -> gc.strokeArc(-s * 0.30, mouthY - s * 0.10, s * 0.60, s * 0.28,
                                   200, -160, javafx.scene.shape.ArcType.OPEN);
            case 1 -> { gc.setFill(Color.web("#4A1E08"));
                        gc.fillOval(-s * 0.20, mouthY - s * 0.20, s * 0.40, s * 0.32); }
            case 2 -> gc.strokeArc(-s * 0.28, mouthY - s * 0.06, s * 0.56, s * 0.26,
                                   20, -160, javafx.scene.shape.ArcType.OPEN);
            case 3 -> { gc.strokeArc(-s * 0.42, mouthY - s * 0.18, s * 0.84, s * 0.42,
                                     200, -160, javafx.scene.shape.ArcType.OPEN);
                        gc.setFill(Color.web(Constants.COLOR_YELLOW));
                        gc.fillText("★", -s * 0.68, eyeY + eyeR * 0.40);
                        gc.fillText("★",  s * 0.34,  eyeY + eyeR * 0.40); }
            default -> gc.strokeLine(-s * 0.22, mouthY, s * 0.22, mouthY);
        }
    }

    /**
     * PARROT — a rainbow-coloured tropical bird with crest, wings, and a hooked beak.
     * Body colour cycles through trailHue so the parrot is always vivid.
     */
    private void renderParrot(GraphicsContext gc) {
        double s = width / 2;
        Color c1 = Color.hsb(trailHue % 360, 0.92, 0.95);
        Color c2 = Color.hsb((trailHue + 70) % 360, 0.95, 1.0);
        Color c3 = Color.hsb((trailHue + 140) % 360, 0.88, 0.90);

        // Glow
        gc.setGlobalAlpha(0.20);
        gc.setFill(c1);
        gc.fillOval(-s - 6, -s - 6, (s + 6) * 2, (s + 6) * 2);
        gc.setGlobalAlpha(1.0);

        // Wings (behind body)
        gc.setFill(c3);
        gc.fillOval(-s * 1.30, -s * 0.30, s * 0.85, s * 1.05);
        gc.setFill(c2);
        gc.fillOval( s * 0.45, -s * 0.30, s * 0.85, s * 1.05);

        // Body
        gc.setFill(c1);
        gc.fillOval(-s, -s, s * 2, s * 2);

        // Belly highlight
        gc.setFill(Color.hsb((trailHue + 35) % 360, 0.50, 1.0, 0.70));
        gc.fillOval(-s * 0.55, -s * 0.20, s * 1.10, s * 0.90);

        // Crest feathers
        gc.setFill(c2);
        gc.fillOval(-s * 0.10, -s * 1.18, s * 0.22, s * 0.45);
        gc.setFill(c3);
        gc.fillOval(-s * 0.28, -s * 1.08, s * 0.22, s * 0.38);
        gc.fillOval( s * 0.06, -s * 1.08, s * 0.22, s * 0.38);

        // Eyes
        double eyeY = -s * 0.22;
        double eyeR = s * 0.26;
        gc.setFill(Color.WHITE);
        gc.fillOval(-s * 0.55 - eyeR, eyeY - eyeR, eyeR * 2, eyeR * 2);
        gc.fillOval( s * 0.55 - eyeR, eyeY - eyeR, eyeR * 2, eyeR * 2);
        double pupilR = eyeR * 0.55;
        double pox = 0, poy = 0;
        switch (expressionState) {
            case 1 -> poy = -eyeR * 0.25;
            case 2 -> poy =  eyeR * 0.25;
            case 3 -> { pox = eyeR * 0.20; poy = -eyeR * 0.30; }
        }
        gc.setFill(Color.web("#0A0A0A"));
        gc.fillOval(-s * 0.55 - pupilR + pox, eyeY - pupilR + poy, pupilR * 2, pupilR * 2);
        gc.fillOval( s * 0.55 - pupilR + pox, eyeY - pupilR + poy, pupilR * 2, pupilR * 2);
        gc.setFill(Color.WHITE);
        double sh = pupilR * 0.38;
        gc.fillOval(-s * 0.55 - sh * 0.5 + pox * 0.4, eyeY - sh * 0.5 + poy * 0.4, sh, sh);
        gc.fillOval( s * 0.55 - sh * 0.5 + pox * 0.4, eyeY - sh * 0.5 + poy * 0.4, sh, sh);

        // Hooked beak (pointing down at the centre bottom)
        gc.setFill(Color.web("#FF8C00"));
        double bkY = s * 0.30;
        gc.fillPolygon(new double[]{ -s * 0.22, s * 0.22,  s * 0.10, -s * 0.10 },
                       new double[]{ bkY,        bkY,       bkY + s * 0.36, bkY + s * 0.36 }, 4);
        gc.fillPolygon(new double[]{ -s * 0.10, s * 0.10, 0 },
                       new double[]{ bkY + s * 0.36, bkY + s * 0.36, bkY + s * 0.60 }, 3);

        // Double-jump stars
        if (expressionState == 3) {
            gc.setFill(Color.web(Constants.COLOR_YELLOW));
            gc.fillText("★", -s * 0.68, eyeY + eyeR * 0.38);
            gc.fillText("★",  s * 0.34,  eyeY + eyeR * 0.38);
        }

        gc.setStroke(Color.hsb(trailHue % 360, 1.0, 1.0, 0.70));
        gc.setLineWidth(1.5);
        gc.strokeOval(-s, -s, s * 2, s * 2);
    }

    /**
     * FROG — a wide-bodied green frog with protruding cartoon eyes and a huge grin.
     * Pupils roll with the rotation angle, making backflips look hilariously alive.
     */
    private void renderFrog(GraphicsContext gc) {
        double s = width / 2;

        // Glow
        gc.setGlobalAlpha(0.20);
        gc.setFill(Color.web("#44FF88"));
        gc.fillOval(-s - 5, -s - 3, (s + 5) * 2, (s + 3) * 2);
        gc.setGlobalAlpha(1.0);

        // Wide body (frog is wider than tall)
        gc.setFill(Color.web("#2D8B35"));
        gc.fillOval(-s * 1.05, -s * 0.75, s * 2.10, s * 1.65);

        // Belly
        gc.setFill(Color.web("#A5D6A7"));
        gc.fillOval(-s * 0.55, -s * 0.05, s * 1.10, s * 0.85);

        // Foot bumps at bottom
        gc.setFill(Color.web("#2D8B35"));
        gc.fillOval(-s * 0.95, s * 0.55, s * 0.50, s * 0.32);
        gc.fillOval( s * 0.45, s * 0.55, s * 0.50, s * 0.32);

        // Eye-bump platforms on top of head
        gc.setFill(Color.web("#388E3C"));
        gc.fillOval(-s * 0.78, -s * 0.80, s * 0.60, s * 0.52);
        gc.fillOval( s * 0.18, -s * 0.80, s * 0.60, s * 0.52);

        // Eye whites
        gc.setFill(Color.WHITE);
        gc.fillOval(-s * 0.75, -s * 0.88, s * 0.52, s * 0.50);
        gc.fillOval( s * 0.23, -s * 0.88, s * 0.52, s * 0.50);

        // Rolling pupils
        double pupilR   = s * 0.19;
        double angleRad = Math.toRadians(rotation);
        double roll     = s * 0.13;
        double pox = Math.sin(angleRad) * roll;
        double poy = -Math.cos(angleRad) * roll * 0.5;
        switch (expressionState) {
            case 1 -> poy -= s * 0.08;
            case 2 -> poy += s * 0.08;
        }
        gc.setFill(Color.web("#0A1A0A"));
        gc.fillOval(-s * 0.75 + (s * 0.26 - pupilR) + pox, -s * 0.88 + (s * 0.25 - pupilR) + poy,
                    pupilR * 2, pupilR * 2);
        gc.fillOval( s * 0.23 + (s * 0.26 - pupilR) + pox, -s * 0.88 + (s * 0.25 - pupilR) + poy,
                    pupilR * 2, pupilR * 2);
        gc.setFill(Color.WHITE);
        double sh = pupilR * 0.40;
        gc.fillOval(-s * 0.49 + pox * 0.3, -s * 0.70 + poy * 0.3, sh, sh);
        gc.fillOval( s * 0.49 + pox * 0.3, -s * 0.70 + poy * 0.3, sh, sh);

        // Wide frog mouth
        gc.setStroke(Color.web("#1A4A1A"));
        gc.setLineWidth(2.5);
        gc.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        double mouthY = s * 0.38;
        switch (expressionState) {
            case 0 -> gc.strokeArc(-s * 0.52, mouthY - s * 0.18, s * 1.04, s * 0.45,
                                   200, -160, javafx.scene.shape.ArcType.OPEN);
            case 1 -> { gc.setFill(Color.web("#FF8A80"));
                        gc.fillOval(-s * 0.30, mouthY - s * 0.25, s * 0.60, s * 0.42); }
            case 2 -> gc.strokeArc(-s * 0.45, mouthY - s * 0.08, s * 0.90, s * 0.35,
                                   20, -160, javafx.scene.shape.ArcType.OPEN);
            case 3 -> { gc.strokeArc(-s * 0.60, mouthY - s * 0.22, s * 1.20, s * 0.55,
                                     200, -160, javafx.scene.shape.ArcType.OPEN);
                        gc.setFill(Color.web(Constants.COLOR_YELLOW));
                        gc.fillText("★", -s * 0.68, mouthY - s * 0.28);
                        gc.fillText("★",  s * 0.38,  mouthY - s * 0.28); }
            default -> gc.strokeLine(-s * 0.35, mouthY, s * 0.35, mouthY);
        }

        gc.setStroke(Color.web("#1B5E20", 0.80));
        gc.setLineWidth(1.8);
        gc.strokeOval(-s * 1.05, -s * 0.75, s * 2.10, s * 1.65);
    }

    // ── Collidable override ───────────────────────────────────────────────────
    @Override
    public Rectangle2D getBounds() {
        double shrink = 5.0;
        return new Rectangle2D(
            x + shrink,
            y + shrink,
            width  - shrink * 2,
            height - shrink * 2
        );
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private double snapRotation(double deg) {
        return Math.round(deg / 90.0) * 90.0 % 360.0;
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────
    public double  getVelocityY()               { return velocityY; }
    public void    setVelocityY(double v)        { this.velocityY = v; }
    public boolean isOnGround()                  { return onGround; }
    public void    setOnGround(boolean og)       { this.onGround = og; }
    public int     getJumpsUsed()                { return jumpsUsed; }
    public double  getRotation()                 { return rotation; }
    public String  getCharacterType()            { return characterType; }
    public void    setCharacterType(String type) { this.characterType = type; }
}
