package com.geometrydash.utils;

import com.geometrydash.interfaces.Animatable;
import com.geometrydash.interfaces.Renderable;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * OOP Concept: Encapsulation — the Particle inner class is private.
 * OOP Concept: Abstraction via Renderable + Animatable interfaces.
 *
 * A simple CPU particle system used for:
 *  - Death explosions (magenta burst)
 *  - Jump puffs (cyan downward)
 *  - Coin sparkles (yellow scatter)
 *  - Win confetti (rainbow)
 */
public class ParticleSystem implements Renderable, Animatable {

    // ── Inner class: single particle ──────────────────────────────────────────
    /**
     * OOP Concept: Encapsulation — Particle is a private implementation detail.
     * External code only sees ParticleSystem; it never touches Particle directly.
     */
    private static class Particle {
        double x, y;
        double vx, vy;
        double life;        // remaining seconds
        double maxLife;
        double r, g, b;     // colour components 0..1
        double size;
        double drag;        // velocity damping per second

        Particle(double x, double y, double vx, double vy,
                 double life, double r, double g, double b, double size) {
            this.x = x; this.y = y;
            this.vx = vx; this.vy = vy;
            this.life = this.maxLife = life;
            this.r = r; this.g = g; this.b = b;
            this.size = size;
            this.drag = 0.88;
        }
    }

    private final List<Particle> particles = new ArrayList<>(256);
    private final Random rng = new Random();

    // ── Emit methods ──────────────────────────────────────────────────────────

    /** Magenta burst on player death. */
    public void emitDeath(double cx, double cy) {
        for (int i = 0; i < Constants.DEATH_PARTICLE_COUNT; i++) {
            double angle  = rng.nextDouble() * Math.PI * 2;
            double speed  = 80 + rng.nextDouble() * 280;
            double life   = Constants.PARTICLE_LIFE_DEATH * (0.6 + rng.nextDouble() * 0.8);
            double size   = 3 + rng.nextDouble() * 6;
            particles.add(new Particle(cx, cy,
                Math.cos(angle) * speed, Math.sin(angle) * speed - 60,
                life,
                1.0, rng.nextDouble() * 0.3, rng.nextDouble() * 0.5 + 0.3,
                size));
        }
    }

    /** Cyan puff emitted below the player on jump. */
    public void emitJump(double cx, double cy) {
        for (int i = 0; i < Constants.JUMP_PARTICLE_COUNT; i++) {
            double angle = Math.PI / 2 + (rng.nextDouble() - 0.5) * Math.PI * 0.6;
            double speed = 40 + rng.nextDouble() * 90;
            particles.add(new Particle(cx, cy,
                Math.cos(angle) * speed, Math.sin(angle) * speed,
                Constants.PARTICLE_LIFE_JUMP,
                0.0, 0.9 + rng.nextDouble() * 0.1, 1.0,
                2 + rng.nextDouble() * 3));
        }
    }

    /** Yellow sparkle on coin collection. */
    public void emitCoin(double cx, double cy) {
        for (int i = 0; i < Constants.COIN_PARTICLE_COUNT; i++) {
            double angle = rng.nextDouble() * Math.PI * 2;
            double speed = 30 + rng.nextDouble() * 120;
            particles.add(new Particle(cx, cy,
                Math.cos(angle) * speed, Math.sin(angle) * speed - 40,
                Constants.PARTICLE_LIFE_COIN,
                1.0, 0.85 + rng.nextDouble() * 0.15, 0.0,
                2 + rng.nextDouble() * 4));
        }
    }

    /** Rainbow confetti burst for win screen. */
    public void emitWin(double cx, double cy) {
        for (int i = 0; i < 60; i++) {
            double hue   = rng.nextDouble() * 360;
            Color col    = Color.hsb(hue, 1.0, 1.0);
            double angle = rng.nextDouble() * Math.PI * 2;
            double speed = 100 + rng.nextDouble() * 350;
            Particle p   = new Particle(cx, cy,
                Math.cos(angle) * speed, Math.sin(angle) * speed - 100,
                0.8 + rng.nextDouble() * 0.6,
                col.getRed(), col.getGreen(), col.getBlue(),
                4 + rng.nextDouble() * 6);
            p.drag = 0.92;
            particles.add(p);
        }
    }

    // ── Update ────────────────────────────────────────────────────────────────
    @Override
    public void update(double dt) {
        Iterator<Particle> it = particles.iterator();
        while (it.hasNext()) {
            Particle p = it.next();
            p.life -= dt;
            if (p.life <= 0) { it.remove(); continue; }

            // Physics
            p.vy += 400 * dt;      // gravity pulls particles down
            p.vx *= Math.pow(p.drag, dt * 60);
            p.vy *= Math.pow(p.drag, dt * 60);
            p.x  += p.vx * dt;
            p.y  += p.vy * dt;
        }
    }

    // ── Render ────────────────────────────────────────────────────────────────
    @Override
    public void render(GraphicsContext gc) {
        gc.save();
        for (Particle p : particles) {
            double alpha = Math.max(0, p.life / p.maxLife);
            gc.setGlobalAlpha(alpha * 0.85);
            gc.setFill(Color.color(p.r, p.g, p.b));
            double s = p.size * (0.5 + 0.5 * alpha); // shrink as they fade
            gc.fillOval(p.x - s / 2, p.y - s / 2, s, s);
        }
        gc.restore();
    }

    @Override
    public void reset() {
        particles.clear();
    }

    public int getCount() { return particles.size(); }
}
