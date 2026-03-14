package com.geometrydash.engine;

import com.geometrydash.interfaces.Animatable;

import java.util.ArrayList;
import java.util.List;

/**
 * OOP Concept: Encapsulation — beat-tracking logic is isolated from rendering.
 * OOP Concept: Observer-like pattern — BeatListeners register and are notified
 *              each time a beat fires, without BeatMapper knowing who they are.
 *
 * BeatMapper accumulates game time and fires registered callbacks on every
 * musical beat (derived from the level's BPM).  Used by HUD to animate the
 * beat visualiser bars in sync with the background music tempo.
 */
public class BeatMapper implements Animatable {

    /**
     * OOP Concept: Interface as callback contract (Observer pattern).
     * Any object that wants beat notifications implements this.
     */
    @FunctionalInterface
    public interface BeatListener {
        void onBeat(int beatNumber);
    }

    // ── State ─────────────────────────────────────────────────────────────────
    private double bpm;
    private double beatInterval;        // seconds per beat = 60 / bpm
    private double timeSinceLastBeat;
    private int    beatCount;

    private final List<BeatListener> listeners = new ArrayList<>();

    // ── Constructor ───────────────────────────────────────────────────────────
    public BeatMapper(double bpm) {
        setBpm(bpm);
    }

    // ── Animatable ────────────────────────────────────────────────────────────
    @Override
    public void update(double dt) {
        timeSinceLastBeat += dt;
        while (timeSinceLastBeat >= beatInterval) {
            timeSinceLastBeat -= beatInterval;
            beatCount++;
            fireBeat(beatCount);
        }
    }

    @Override
    public void reset() {
        timeSinceLastBeat = 0;
        beatCount         = 0;
    }

    // ── Listener management ───────────────────────────────────────────────────
    public void addListener(BeatListener l)    { listeners.add(l);    }
    public void removeListener(BeatListener l) { listeners.remove(l); }

    private void fireBeat(int beat) {
        for (BeatListener l : listeners) l.onBeat(beat);
    }

    // ── Configuration ─────────────────────────────────────────────────────────
    public void setBpm(double bpm) {
        this.bpm          = bpm;
        this.beatInterval = 60.0 / bpm;
    }

    public double getBpm()              { return bpm; }
    public double getBeatInterval()     { return beatInterval; }
    public double getTimeSinceLastBeat(){ return timeSinceLastBeat; }

    /**
     * Returns a 0..1 value representing how far we are through the current beat.
     * 0 = just fired, 1 = about to fire again.
     * Useful for smooth animations driven by the beat.
     */
    public double getBeatPhase() {
        return timeSinceLastBeat / beatInterval;
    }
}
