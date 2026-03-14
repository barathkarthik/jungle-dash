package com.geometrydash.entities;

import com.geometrydash.interfaces.Animatable;
import com.geometrydash.interfaces.Collidable;
import com.geometrydash.interfaces.Renderable;
import javafx.geometry.Rectangle2D;

/**
 * OOP Concept: Abstraction — the root abstract base class of the entity hierarchy.
 * Every visible, updatable game object inherits from GameObject.
 *
 * Encapsulation: x, y, width, height are private with protected setters/getters
 * so subclasses can read/write them while external code cannot corrupt state.
 *
 * Polymorphism: render() and update() are abstract, forcing each subclass to
 * provide its own implementation.  The engine only needs to know "List<GameObject>"
 * and can call render()/update() on all of them uniformly.
 *
 * Inheritance: Player, Obstacle, Collectible all extend this class and receive
 * getBounds(), isActive(), setActive() for free.
 */
public abstract class GameObject implements Renderable, Animatable, Collidable {

    // ── Encapsulated state ────────────────────────────────────────────────────
    protected double  x;
    protected double  y;
    protected double  width;
    protected double  height;
    protected boolean active;   // false = should be removed from the game world

    // ── Constructor ───────────────────────────────────────────────────────────
    protected GameObject(double x, double y, double width, double height) {
        this.x      = x;
        this.y      = y;
        this.width  = width;
        this.height = height;
        this.active = true;
    }

    // ── Collidable default implementation ─────────────────────────────────────
    /**
     * Returns the full bounding box by default.
     * Subclasses (e.g. Spike) override this to return a tighter hitbox.
     */
    @Override
    public Rectangle2D getBounds() {
        return new Rectangle2D(x, y, width, height);
    }

    // ── Abstract methods each subclass MUST implement ─────────────────────────
    @Override
    public abstract void render(javafx.scene.canvas.GraphicsContext gc);

    @Override
    public abstract void update(double dt);

    // ── Getters & Setters (Encapsulation) ────────────────────────────────────
    public double  getX()      { return x; }
    public double  getY()      { return y; }
    public double  getWidth()  { return width; }
    public double  getHeight() { return height; }
    public boolean isActive()  { return active; }

    public void setX(double x)          { this.x = x; }
    public void setY(double y)          { this.y = y; }
    public void setActive(boolean active){ this.active = active; }

    /** Default reset — subclasses override for richer behaviour. */
    @Override
    public void reset() {
        active = true;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[x=" + (int)x + ",y=" + (int)y + "]";
    }
}
