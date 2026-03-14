/**
 * Module descriptor for VOID DASH.
 * Declares required JavaFX modules and opens the main package
 * to the javafx.graphics module so Application.launch() works.
 */
module voiddash {
    requires javafx.controls;
    requires javafx.graphics;
    requires java.desktop;          // for javax.sound.sampled

    // JavaFX needs reflective access to Application subclasses
    opens com.geometrydash.main to javafx.graphics;
}
