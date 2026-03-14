package com.geometrydash.main;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * OOP Concept: Inheritance — extends JavaFX Application.
 * OOP Concept: Encapsulation — Main stays minimal; all logic is in GameWindow.
 *
 * Entry point for VOID DASH.
 * JavaFX requires a class extending Application with a start(Stage) method.
 * We keep Main thin and delegate everything to GameWindow.
 *
 * To run (after compiling):
 *   java --module-path libs/javafx-sdk/lib --add-modules javafx.controls,javafx.graphics,java.desktop
 *        -cp out com.geometrydash.main.Main
 */
public class Main extends Application {

    /**
     * JavaFX entry point — called on the JavaFX Application Thread.
     * OOP Concept: Polymorphism — overrides Application.start().
     */
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle(com.geometrydash.utils.Constants.WINDOW_TITLE);
        primaryStage.setResizable(false);

        // GameWindow sets up and owns the stage
        new GameWindow(primaryStage);
    }

    /**
     * Standard Java entry point.
     * JavaFX's launch() bootstraps the toolkit and calls start() on the FX thread.
     */
    public static void main(String[] args) {
        launch(args);
    }
}
