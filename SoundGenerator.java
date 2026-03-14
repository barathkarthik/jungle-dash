import java.io.*;

/**
 * Generates all required game sound effects as WAV files using raw PCM math.
 * No external libraries needed — pure java.io only.
 * Run: javac SoundGenerator.java && java SoundGenerator
 */
public class SoundGenerator {

    static final int SAMPLE_RATE = 44100;

    public static void main(String[] args) throws Exception {
        new File("assets/audio").mkdirs();
        writeJump();
        writeDeath();
        writeCoin();
        writeWin();
        writeBgMusic();
        System.out.println("All 5 sounds generated in assets/audio/");
    }

    // ── Jump: quick upward frequency sweep (chirp) ────────────────────────────
    static void writeJump() throws Exception {
        int frames = (int)(SAMPLE_RATE * 0.18);
        short[] pcm = new short[frames];
        for (int i = 0; i < frames; i++) {
            double t   = (double) i / SAMPLE_RATE;
            double env = Math.exp(-t * 14.0);
            double freq = 300 + 900 * (1.0 - Math.exp(-t * 22.0));
            pcm[i] = (short)(env * 26000 * Math.sin(2 * Math.PI * freq * t));
        }
        writeWav("assets/audio/jump.wav", pcm);
        System.out.println("  jump.wav");
    }

    // ── Death: descending buzzy wail ──────────────────────────────────────────
    static void writeDeath() throws Exception {
        int frames = (int)(SAMPLE_RATE * 0.70);
        short[] pcm = new short[frames];
        for (int i = 0; i < frames; i++) {
            double t   = (double) i / SAMPLE_RATE;
            double env = Math.exp(-t * 3.5);
            double freq = 480 * Math.exp(-t * 3.0);
            double wave = 0.6 * Math.sin(2 * Math.PI * freq * t)
                        + 0.3 * Math.sin(2 * Math.PI * freq * 2.01 * t)
                        + 0.1 * Math.sin(2 * Math.PI * freq * 3.0  * t);
            pcm[i] = (short)(env * 26000 * wave);
        }
        writeWav("assets/audio/death.wav", pcm);
        System.out.println("  death.wav");
    }

    // ── Coin: bright ding with quick decay ────────────────────────────────────
    static void writeCoin() throws Exception {
        int frames = (int)(SAMPLE_RATE * 0.22);
        short[] pcm = new short[frames];
        for (int i = 0; i < frames; i++) {
            double t   = (double) i / SAMPLE_RATE;
            double env = Math.exp(-t * 18.0);
            double f1  = 1050.0, f2 = 1575.0;
            pcm[i] = (short)(env * 28000
                    * (0.65 * Math.sin(2 * Math.PI * f1 * t)
                     + 0.35 * Math.sin(2 * Math.PI * f2 * t)));
        }
        writeWav("assets/audio/coin.wav", pcm);
        System.out.println("  coin.wav");
    }

    // ── Win: short ascending fanfare (4 notes) ────────────────────────────────
    static void writeWin() throws Exception {
        double[] notes = { 523.25, 659.25, 783.99, 1046.50 };  // C5 E5 G5 C6
        double noteLen = 0.14, totalLen = notes.length * noteLen + 0.25;
        int frames = (int)(SAMPLE_RATE * totalLen);
        short[] pcm = new short[frames];
        for (int n = 0; n < notes.length; n++) {
            int start = (int)(n * noteLen * SAMPLE_RATE);
            int end   = (int)((n * noteLen + noteLen * 1.4) * SAMPLE_RATE);
            end = Math.min(end, frames);
            for (int i = start; i < end; i++) {
                double t   = (double)(i - start) / SAMPLE_RATE;
                double env = Math.sin(Math.PI * t / (noteLen * 1.4));
                env = env * env;
                double wave = 0.7 * Math.sin(2 * Math.PI * notes[n] * t)
                            + 0.3 * Math.sin(2 * Math.PI * notes[n] * 2 * t);
                pcm[i] += (short)(env * 22000 * wave);
            }
        }
        writeWav("assets/audio/win.wav", pcm);
        System.out.println("  win.wav");
    }

    // ── BG Music: simple 4-bar looping beat (kick + bass + arpeggio) ─────────
    static void writeBgMusic() throws Exception {
        double bpm = 128;
        double beat = 60.0 / bpm;
        double loopLen = beat * 16;   // 16 beats loop
        int frames = (int)(SAMPLE_RATE * loopLen);
        double[] buf = new double[frames];

        // Bass notes pattern (root + fifth)
        double[] bassFreqs = { 65.41, 65.41, 87.31, 65.41,
                               73.42, 73.42, 65.41, 65.41 };
        double[] arpFreqs  = { 261.6, 329.6, 392.0, 523.3,
                               293.7, 349.2, 440.0, 587.3 };

        for (int b = 0; b < 16; b++) {
            int beatStart = (int)(b * beat * SAMPLE_RATE);
            int beatEnd   = (int)((b + 1) * beat * SAMPLE_RATE);

            double bf = bassFreqs[b % bassFreqs.length];
            double af = arpFreqs[b % arpFreqs.length];

            // Kick on beats 0, 4, 8, 12
            if (b % 4 == 0) {
                addKick(buf, beatStart, SAMPLE_RATE);
            }
            // Snare on beats 2, 6, 10, 14
            if (b % 4 == 2) {
                addSnare(buf, beatStart, SAMPLE_RATE);
            }
            // Hi-hat every beat
            addHihat(buf, beatStart, SAMPLE_RATE);
            if (b % 2 == 1) addHihat(buf, beatStart + (int)(beat * SAMPLE_RATE / 2), SAMPLE_RATE);

            // Bass line (whole beat)
            for (int i = beatStart; i < Math.min(beatEnd, frames); i++) {
                double t   = (double)(i - beatStart) / SAMPLE_RATE;
                double env = Math.exp(-t * 3.5);
                buf[i] += 0.30 * env
                        * (0.7 * Math.sin(2 * Math.PI * bf * t)
                         + 0.3 * Math.sin(2 * Math.PI * bf * 2 * t));
            }

            // Arpeggio (16th note blips, 4 per beat)
            for (int sixteenth = 0; sixteenth < 4; sixteenth++) {
                int sStart = beatStart + (int)(sixteenth * beat / 4 * SAMPLE_RATE);
                double duration = beat / 4 * 0.55;
                int sEnd = sStart + (int)(duration * SAMPLE_RATE);
                for (int i = sStart; i < Math.min(sEnd, frames); i++) {
                    double t   = (double)(i - sStart) / SAMPLE_RATE;
                    double env = Math.sin(Math.PI * t / duration);
                    env = env * env;
                    double freq = af * (1 + 0.5 * sixteenth);
                    if (freq > 2000) freq = af;
                    buf[i] += 0.18 * env * Math.sin(2 * Math.PI * freq * t);
                }
            }
        }

        // Normalize and convert to PCM
        double peak = 0;
        for (double s : buf) peak = Math.max(peak, Math.abs(s));
        short[] pcm = new short[frames];
        for (int i = 0; i < frames; i++) {
            pcm[i] = (short)((buf[i] / (peak == 0 ? 1 : peak)) * 28000);
        }
        writeWav("assets/audio/bgmusic.wav", pcm);
        System.out.println("  bgmusic.wav");
    }

    static void addKick(double[] buf, int start, int sr) {
        int dur = (int)(sr * 0.22);
        for (int i = 0; i < dur && start + i < buf.length; i++) {
            double t   = (double) i / sr;
            double env = Math.exp(-t * 22.0);
            double freq = 200 * Math.exp(-t * 28.0) + 40;
            buf[start + i] += 0.55 * env * Math.sin(2 * Math.PI * freq * t);
        }
    }

    static void addSnare(double[] buf, int start, int sr) {
        int dur = (int)(sr * 0.12);
        for (int i = 0; i < dur && start + i < buf.length; i++) {
            double t   = (double) i / sr;
            double env = Math.exp(-t * 28.0);
            double noise = (Math.random() * 2 - 1);
            double tone  = Math.sin(2 * Math.PI * 200 * t);
            buf[start + i] += 0.28 * env * (0.5 * tone + 0.5 * noise);
        }
    }

    static void addHihat(double[] buf, int start, int sr) {
        int dur = (int)(sr * 0.04);
        for (int i = 0; i < dur && start + i < buf.length; i++) {
            double t   = (double) i / sr;
            double env = Math.exp(-t * 80.0);
            buf[start + i] += 0.10 * env * (Math.random() * 2 - 1);
        }
    }

    // ── WAV writer (PCM 44100 Hz, 16-bit, mono) ───────────────────────────────
    static void writeWav(String path, short[] samples) throws Exception {
        int numSamples  = samples.length;
        int dataBytes   = numSamples * 2;
        int totalBytes  = 36 + dataBytes;

        try (DataOutputStream dos = new DataOutputStream(
                new BufferedOutputStream(new FileOutputStream(path)))) {

            // RIFF header
            writeStr(dos, "RIFF");
            writeInt32LE(dos, totalBytes);
            writeStr(dos, "WAVE");

            // fmt chunk
            writeStr(dos, "fmt ");
            writeInt32LE(dos, 16);            // chunk size
            writeInt16LE(dos, 1);             // PCM
            writeInt16LE(dos, 1);             // mono
            writeInt32LE(dos, SAMPLE_RATE);   // sample rate
            writeInt32LE(dos, SAMPLE_RATE * 2); // byte rate
            writeInt16LE(dos, 2);             // block align
            writeInt16LE(dos, 16);            // bits per sample

            // data chunk
            writeStr(dos, "data");
            writeInt32LE(dos, dataBytes);
            for (short s : samples) {
                dos.write(s & 0xFF);
                dos.write((s >> 8) & 0xFF);
            }
        }
    }

    static void writeStr(DataOutputStream dos, String s) throws Exception {
        dos.write(s.getBytes("ASCII"));
    }
    static void writeInt32LE(DataOutputStream dos, int v) throws Exception {
        dos.write(v & 0xFF); dos.write((v >> 8) & 0xFF);
        dos.write((v >> 16) & 0xFF); dos.write((v >> 24) & 0xFF);
    }
    static void writeInt16LE(DataOutputStream dos, int v) throws Exception {
        dos.write(v & 0xFF); dos.write((v >> 8) & 0xFF);
    }
}
