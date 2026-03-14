package com.geometrydash.audio;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

/**
 * OOP Concept: Encapsulation — wraps javax.sound.sampled.Clip in a safe shell.
 * If the audio file is missing or the audio system fails, the wrapper silently
 * degrades (valid = false) so the game never crashes due to missing sounds.
 *
 * OOP Concept: Encapsulation of platform-specific API (javax.sound.sampled).
 */
public class SoundClip {

    private Clip    clip;
    private boolean valid;
    private float   volume = 0.85f;   // 0.0 .. 1.0

    /**
     * Load a WAV audio file from the file system.
     * If the file is missing or unsupported, the clip is silently invalid.
     *
     * @param filePath path to the .wav file
     */
    public SoundClip(String filePath) {
        try {
            File f = new File(filePath);
            if (!f.exists()) {
                valid = false;
                return;
            }
            AudioInputStream ais = AudioSystem.getAudioInputStream(f);
            clip = AudioSystem.getClip();
            clip.open(ais);
            setVolume(volume);
            valid = true;
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            // Graceful degradation — no crash
            System.out.println("[SoundClip] Could not load '" + filePath + "': " + e.getMessage());
            valid = false;
        }
    }

    /** Play from the beginning (non-blocking). No-op if invalid. */
    public void play() {
        if (!valid) return;
        try {
            clip.stop();
            clip.setFramePosition(0);
            clip.start();
        } catch (Exception e) {
            valid = false;
        }
    }

    /** Loop indefinitely. No-op if invalid. */
    public void loop() {
        if (!valid) return;
        try {
            clip.setFramePosition(0);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        } catch (Exception e) {
            valid = false;
        }
    }

    /** Stop playback. No-op if invalid. */
    public void stop() {
        if (!valid) return;
        try { clip.stop(); } catch (Exception ignored) {}
    }

    /** Set volume 0.0 (silent) .. 1.0 (full). No-op if invalid. */
    public void setVolume(float v) {
        this.volume = v;
        if (!valid) return;
        try {
            FloatControl ctrl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            // Convert linear volume to decibels
            float dB = (v <= 0.0f) ? ctrl.getMinimum()
                                    : (float)(20.0 * Math.log10(v));
            ctrl.setValue(Math.max(ctrl.getMinimum(), Math.min(ctrl.getMaximum(), dB)));
        } catch (IllegalArgumentException ignored) {}
    }

    public boolean isValid() { return valid; }
}
