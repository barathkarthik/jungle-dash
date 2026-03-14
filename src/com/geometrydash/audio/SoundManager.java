package com.geometrydash.audio;

import com.geometrydash.utils.Constants;

/**
 * OOP Concept: Singleton Design Pattern + Encapsulation.
 * SoundManager is the single access point for all audio.
 * It loads SoundClip instances from assets/audio/ and exposes
 * named play methods.  If any audio file is missing, the corresponding
 * SoundClip is silently invalid — the game never throws due to audio issues.
 *
 * OOP Concept: Abstraction — callers just call playJump(), playDeath(), etc.
 * They never touch javax.sound.sampled directly.
 */
public class SoundManager {

    // ── Singleton ─────────────────────────────────────────────────────────────
    private static SoundManager instance;

    public static SoundManager getInstance() {
        if (instance == null) {
            instance = new SoundManager();
        }
        return instance;
    }

    /** Force reload all clips (call if audio files were added after first init). */
    public static void reset() { instance = null; }

    // ── Sound clips ───────────────────────────────────────────────────────────
    private final SoundClip jumpClip;
    private final SoundClip deathClip;
    private final SoundClip coinClip;
    private final SoundClip winClip;
    private final SoundClip musicClip;

    private boolean musicEnabled = true;

    private SoundManager() {
        // All constructors handle missing files gracefully (valid=false)
        jumpClip  = new SoundClip(Constants.AUDIO_DIR + "jump.wav");
        deathClip = new SoundClip(Constants.AUDIO_DIR + "death.wav");
        coinClip  = new SoundClip(Constants.AUDIO_DIR + "coin.wav");
        winClip   = new SoundClip(Constants.AUDIO_DIR + "win.wav");
        musicClip = new SoundClip(Constants.AUDIO_DIR + "bgmusic.wav");

        // Set volumes
        jumpClip.setVolume(0.7f);
        deathClip.setVolume(0.8f);
        coinClip.setVolume(0.6f);
        winClip.setVolume(0.9f);
        musicClip.setVolume(0.5f);
    }

    // ── Playback methods ──────────────────────────────────────────────────────

    /** Play jump sound effect. */
    public void playJump()  { jumpClip.play();  }

    /** Play death explosion sound. */
    public void playDeath() { deathClip.play(); }

    /** Play coin collection chime. */
    public void playCoin()  { coinClip.play();  }

    /** Play win fanfare. */
    public void playWin()   { winClip.play();   }

    /** Start background music loop. */
    public void startMusic() {
        if (musicEnabled) musicClip.loop();
    }

    /** Stop background music. */
    public void stopMusic() { musicClip.stop(); }

    /** Toggle music on/off. */
    public void toggleMusic() {
        musicEnabled = !musicEnabled;
        if (musicEnabled) startMusic(); else stopMusic();
    }

    public boolean isMusicEnabled() { return musicEnabled; }
}
