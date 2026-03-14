package com.geometrydash.utils;

/**
 * OOP Concept: Encapsulation — groups related pure-function math utilities.
 * Static utility class providing easing functions used throughout the UI
 * for smooth transitions, spring animations, and interpolations.
 */
public final class AnimationFrame {

    private AnimationFrame() {}

    /**
     * Linear interpolation between a and b by fraction t (0..1).
     */
    public static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    /**
     * Smooth step — ease-in-out cubic (S-curve).
     * t must be in [0, 1].
     */
    public static double smoothStep(double t) {
        t = Math.max(0, Math.min(1, t));
        return t * t * (3 - 2 * t);
    }

    /**
     * Ease-out cubic — fast start, slow end.
     */
    public static double easeOut(double t) {
        t = Math.max(0, Math.min(1, t));
        return 1 - Math.pow(1 - t, 3);
    }

    /**
     * Ease-in cubic — slow start, fast end.
     */
    public static double easeIn(double t) {
        t = Math.max(0, Math.min(1, t));
        return t * t * t;
    }

    /**
     * Bounce a value between 0..1 using a sine wave driven by time.
     * @param time      absolute time in seconds
     * @param frequency oscillations per second
     */
    public static double pulse(double time, double frequency) {
        return (1.0 + Math.sin(time * frequency * Math.PI * 2)) * 0.5;
    }

    /**
     * Clamp a value to [min, max].
     */
    public static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    /**
     * Map a value from one range to another.
     */
    public static double map(double value, double inMin, double inMax,
                             double outMin, double outMax) {
        double t = (value - inMin) / (inMax - inMin);
        return outMin + t * (outMax - outMin);
    }
}
