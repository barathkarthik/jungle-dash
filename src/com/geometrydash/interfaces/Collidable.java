package com.geometrydash.interfaces;

import javafx.geometry.Rectangle2D;

/**
 * OOP Concept: Abstraction via Interface + Default Methods (Java 8+).
 * Any object that participates in collision detection implements Collidable.
 * The getBounds() method is abstract — each object defines its own hitbox.
 * isCollidingWith() is a DEFAULT method — shared AABB logic lives here once,
 * so all implementors get it for free (open/closed principle in action).
 */
public interface Collidable {

    /**
     * Returns the axis-aligned bounding box (AABB) for this object.
     * Implementors may shrink the bounds for fairer "pixel-perfect-ish" collision.
     *
     * @return a Rectangle2D representing this object's collision area
     */
    Rectangle2D getBounds();

    /**
     * Default AABB intersection test. Implementors rarely override this.
     * OOP Concept: Default interface method — shared behaviour without inheritance.
     *
     * @param other the other Collidable to test against
     * @return true if the two bounding boxes intersect
     */
    default boolean isCollidingWith(Collidable other) {
        Rectangle2D a = this.getBounds();
        Rectangle2D b = other.getBounds();
        // Standard AABB overlap test
        return a.getMinX() < b.getMaxX()
            && a.getMaxX() > b.getMinX()
            && a.getMinY() < b.getMaxY()
            && a.getMaxY() > b.getMinY();
    }
}
