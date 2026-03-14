package com.geometrydash.utils;

import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.io.InputStream;

/**
 * OOP Concept: Encapsulation — centralises asset loading with graceful fallback.
 * If a custom font file is missing, the game still runs with a system monospace font.
 * This class is the single point of truth for all resource loading.
 */
public final class SpriteLoader {

    private SpriteLoader() {}

    /**
     * Load a TrueType font from the given classpath/file path.
     * Falls back to a system monospace bold font if the file is missing.
     *
     * @param resourcePath path relative to classpath (e.g. "/fonts/myfont.ttf")
     * @param size         desired font size in points
     * @return a Font — never null
     */
    public static Font loadFont(String resourcePath, double size) {
        try {
            InputStream is = SpriteLoader.class.getResourceAsStream(resourcePath);
            if (is != null) {
                Font font = Font.loadFont(is, size);
                if (font != null) return font;
            }
        } catch (Exception ignored) {
            // Silently fall through to system font
        }
        // Graceful degradation to a system monospace font
        return Font.font("Monospace", FontWeight.BOLD, size);
    }

    /**
     * Load a font from the file system (for fonts placed in assets/ folder).
     * Falls back to system font on any error.
     */
    public static Font loadFontFromFile(String filePath, double size) {
        try {
            java.io.File f = new java.io.File(filePath);
            if (f.exists()) {
                Font font = Font.loadFont(f.toURI().toString(), size);
                if (font != null) return font;
            }
        } catch (Exception ignored) {}
        return Font.font("Monospace", FontWeight.BOLD, size);
    }

    /**
     * Returns a boldface system font at the given size.
     * Tries several good-looking monospace options in order.
     */
    public static Font systemFont(double size) {
        for (String name : new String[]{"Courier New", "Consolas", "Monospace"}) {
            Font f = Font.font(name, FontWeight.BOLD, size);
            if (!f.getFamily().equals("System")) return f;
        }
        return Font.font("Monospace", FontWeight.BOLD, size);
    }

    /** Thin variant of the system font. */
    public static Font systemFontLight(double size) {
        return Font.font("Monospace", size);
    }
}
