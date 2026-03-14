package com.geometrydash.interfaces;

import javafx.scene.canvas.GraphicsContext;

/**
 * OOP Concept: Abstraction via Interface.
 * Any object that can be drawn to the JavaFX canvas implements Renderable.
 * The caller only needs to know "this can be drawn" — not HOW it draws itself.
 * This is the classic "program to an interface, not an implementation" principle.
 */
public interface Renderable {

    /**
     * Draw this object onto the provided GraphicsContext.
     * The implementor is responsible for saving/restoring gc state if needed.
     *
     * @param gc the JavaFX canvas graphics context
     */
    void render(javafx.scene.canvas.GraphicsContext gc);
}
