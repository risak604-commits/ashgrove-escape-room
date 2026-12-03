package com.ashgrove.escape.audio;

import java.util.Random;

/**
 * Procedural synthesis of every sound in the game, so the game ships with no binary audio assets.
 * Output is 16-bit signed little-endian mono PCM at {@link #RATE} Hz.
 */
public final class SoundSynth {
    public static final float RATE = 22050f;

    private SoundSynth() {
    }

    // ------------------------------------------------------------------ public API

    public static byte[] sfx(Sfx s) {
        float[] b = switch (s) {
            case CLICK -> click();
            case HOVER -> hover();
            case PAGE -> page();
            case PICKUP -> chime(new double[]{880, 1318.5}, 0.09, 0.5);
            case UNLOCK -> unlock();
            case ERROR -> error();
            case SUCCESS -> chime(new double[]{523.25, 659.25, 783.99, 1046.5}, 0.09, 0.9);
            case HINT -> chime(new double[]{1174.7, 880}, 0.16, 0.8);
            case TICK -> tick(0.6);
            case WARNING -> warning();
            case DOOR -> door();
            case COMBINE -> combine();
            case WIRE -> wire();
            case SPARK -> spark();
            case SLIDE -> slide();
            case DIAL -> tick(0.35);
            case TYPE -> type();
            case WIN -> chime(new double[]{392, 523.25, 659.25, 783.99, 1046.5, 1318.5}, 0.14, 2.2);
            case LOSE -> lose();
        };
        return toPcm(b);
    }

    public static byte[] music(MusicTrack t) {
        float[] b = switch (t) {
            case MENU -> pianoTrack(new int[][]{{57, 60, 64}, {53, 57, 60}, {48, 52, 55}, {52, 56, 59}},
                    new int[]{69, 72, 71, 69, 65, 64, 67, 68}, 66, 0x3EA1L, false);
            case STUDY -> pianoTrack(new int[][]{{50, 53, 57}, {46, 50, 53}, {53, 57, 60}, {45, 49, 52}},
                    new int[]{62, 65, 69, 67, 65, 62, 64, 61}, 60, 0x51DL, true);
            case LAB -> labTrack();
            case TOMB -> tombTrack();
            case ENDING -> pianoTrack(new int[][]{{48, 52, 55}, {55, 59, 62}, {57, 60, 64}, {53, 57, 60}},
                    new int[]{72, 74, 76, 79, 76, 74, 72, 74}, 72, 0xE4DL, false);
        };
        return toPcm(b);
    }

    // ------------------------------------------------------------------ sfx recipes

    private static float[] click() {
        float[] b = buf(0.06);
        Random r = new Random(1);
        for (int i = 0; i < b.length; i++) {
            double t = i / RATE;
            double env = Math.exp(-t * 90);
            b[i] = (float) (env * (0.6 * Math.sin(2 * Math.PI * 1900 * t) + 0.3 * (r.nextDouble() * 2 - 1)));
        }
        return b;
    }

    private static float[] hover() {
        float[] b = buf(0.05);
        for (int i = 0; i < b.length; i++) {
            double t = i / RATE;
            b[i] = (float) (0.18 * Math.exp(-t * 70) * Math.sin(2 * Math.PI * 2600 * t));
        }
        return b;
    }

    private static float[] tick(double gain) {
        float[] b = buf(0.08);
        Random r = new Random(7);
        for (int i = 0; i < b.length; i++) {
            double t = i / RATE;
            double env = Math.exp(-t * 120);
            b[i] = (float) (gain * env * (0.7 * Math.sin(2 * Math.PI * 3100 * t) + 0.4 * (r.nextDouble() * 2 - 1)));
        }
        return b;
    }

    private static float[] page() {
        float[] b = buf(0.35);
        Random r = new Random(3);
        double lp = 0;
        for (int i = 0; i < b.length; i++) {
            double t = i / RATE;
            double env = Math.sin(Math.PI * Math.min(1, t / 0.35)) * 0.5;
            double alpha = 0.15 + 0.5 * t / 0.35;
            lp += alpha * ((r.nextDouble() * 2 - 1) - lp);
            b[i] = (float) (env * lp);
        }
        return b;
    }

    private static float[] chime(double[] freqs, double spacing, double length) {
        float[] b = buf(length + spacing * freqs.length);
        for (int n = 0; n < freqs.length; n++) {
            int start = (int) (n * spacing * RATE);
            bell(b, start, freqs[n], length, 0.35);
        }
        return b;
    }

    private static float[] unlock() {
        float[] b = buf(0.9);
        Random r = new Random(11);
        // Two mechanical clunks then a bright ring.
        for (int k = 0; k < 2; k++) {
            int start = (int) (k * 0.12 * RATE);
            for (int i = 0; i < 0.12 * RATE && start + i < b.length; i++) {
                double t = i / RATE;
                double env = Math.exp(-t * 45);
                b[start + i] += (float) (env * (0.6 * Math.sin(2 * Math.PI * (140 - k * 30) * t)
                        + 0.35 * (r.nextDouble() * 2 - 1) * Math.exp(-t * 120)));
            }
        }
        bell(b, (int) (0.26 * RATE), 1567.98, 0.6, 0.3);
        bell(b, (int) (0.30 * RATE), 2093.0, 0.5, 0.2);
        return b;
    }

    private static float[] error() {
        float[] b = buf(0.38);
        for (int i = 0; i < b.length; i++) {
            double t = i / RATE;
            double env = t < 0.3 ? 1 : Math.max(0, 1 - (t - 0.3) / 0.08);
            double f = 110 - 20 * t;
            double saw = 2 * ((t * f) % 1) - 1;
            b[i] = (float) (0.35 * env * (0.6 * saw + 0.4 * Math.sin(2 * Math.PI * f * 1.5 * t)));
        }
        return lowpass(b, 0.25);
    }

    private static float[] warning() {
        float[] b = buf(0.7);
        for (int i = 0; i < b.length; i++) {
            double t = i / RATE;
            double f = t < 0.35 ? 880 : 660;
            double local = t < 0.35 ? t : t - 0.35;
            double env = Math.exp(-local * 6);
            b[i] = (float) (0.3 * env * Math.signum(Math.sin(2 * Math.PI * f * t)) * 0.5
                    + 0.2 * env * Math.sin(2 * Math.PI * f * t));
        }
        return lowpass(b, 0.4);
    }

    private static float[] door() {
        float[] b = buf(1.4);
        Random r = new Random(5);
        double phase = 0;
        for (int i = 0; i < b.length; i++) {
            double t = i / RATE;
            double f = 180 + 120 * Math.sin(t * 3.1) + 40 * Math.sin(t * 17);
            phase += f / RATE;
            double env = Math.min(1, t * 6) * Math.max(0, 1 - t / 1.4);
            double grit = (r.nextDouble() * 2 - 1) * 0.3;
            b[i] = (float) (0.4 * env * (Math.sin(2 * Math.PI * phase) * (0.6 + grit)));
        }
        float[] thud = buf(0.3);
        for (int i = 0; i < thud.length; i++) {
            double t = i / RATE;
            thud[i] = (float) (0.8 * Math.exp(-t * 18) * Math.sin(2 * Math.PI * 60 * t));
        }
        mix(b, thud, (int) (1.05 * RATE));
        return lowpass(b, 0.3);
    }

    private static float[] combine() {
        float[] b = buf(0.6);
        Random r = new Random(9);
        for (int i = 0; i < 0.08 * RATE; i++) {
            double t = i / RATE;
            b[i] += (float) (0.5 * Math.exp(-t * 60) * (r.nextDouble() * 2 - 1));
        }
        bell(b, (int) (0.05 * RATE), 987.77, 0.5, 0.3);
        bell(b, (int) (0.12 * RATE), 1479.98, 0.45, 0.25);
        return b;
    }

    private static float[] wire() {
        float[] b = buf(0.12);
        Random r = new Random(13);
        for (int i = 0; i < b.length; i++) {
            double t = i / RATE;
            b[i] = (float) (Math.exp(-t * 50) * (0.4 * Math.sin(2 * Math.PI * 420 * t) + 0.3 * (r.nextDouble() * 2 - 1)));
        }
        return b;
    }

    private static float[] spark() {
        float[] b = buf(0.9);
        Random r = new Random(17);
        for (int i = 0; i < b.length; i++) {
            double t = i / RATE;
            double crackle = r.nextDouble() < 0.02 ? (r.nextDouble() * 2 - 1) : 0;
            double hum = 0.25 * Math.sin(2 * Math.PI * 100 * t) + 0.1 * Math.sin(2 * Math.PI * 300 * t);
            double env = Math.min(1, t * 4) * Math.max(0, 1 - t / 0.9);
            b[i] = (float) (env * (hum + 0.9 * crackle));
        }
        return b;
    }

    private static float[] slide() {
        float[] b = buf(0.16);
        Random r = new Random(19);
        double lp = 0;
        for (int i = 0; i < b.length; i++) {
            double t = i / RATE;
            lp += 0.2 * ((r.nextDouble() * 2 - 1) - lp);
            double env = Math.sin(Math.PI * t / 0.16);
            b[i] = (float) (0.6 * env * lp + 0.2 * Math.exp(-(0.16 - t) * 80) * Math.sin(2 * Math.PI * 200 * t));
        }
        return b;
    }

    private static float[] type() {
        float[] b = buf(0.07);
        Random r = new Random(23);
        for (int i = 0; i < b.length; i++) {
            double t = i / RATE;
            b[i] = (float) (Math.exp(-t * 110) * (0.35 * (r.nextDouble() * 2 - 1) + 0.3 * Math.sin(2 * Math.PI * 900 * t)));
        }
        return b;
    }

    private static float[] lose() {
        float[] b = buf(2.6);
        double[] notes = {392, 349.23, 311.13, 261.63};
        for (int n = 0; n < notes.length; n++) {
            pluck(b, (int) (n * 0.45 * RATE), notes[n], 1.6, 0.35);
        }
        return lowpass(b, 0.35);
    }

    // ------------------------------------------------------------------ music recipes

    /** Melancholic piano-like progression with a pad and sparse melody. One loop = 4 bars × 2. */
    private static float[] pianoTrack(int[][] chords, int[] melody, int bassMidi, long seed, boolean crackle) {
        double bpm = 66;
        double beat = 60 / bpm;
        int bars = chords.length * 2;
        float[] b = buf(bars * 4 * beat);
        Random r = new Random(seed);
        for (int bar = 0; bar < bars; bar++) {
            int[] chord = chords[bar % chords.length];
            double barStart = bar * 4 * beat;
            // Pad
            for (int note : chord) {
                pad(b, barStart, 4 * beat, midi(note), 0.05);
            }
            // Bass
            pluck(b, (int) (barStart * RATE), midi(chord[0] - 12), 3.5 * beat, 0.22);
            // Arpeggio
            int[] pattern = {0, 1, 2, 1, 0, 2, 1, 2};
            for (int k = 0; k < 8; k++) {
                int note = chord[pattern[k]] + 12;
                double start = barStart + k * beat / 2;
                pluck(b, (int) (start * RATE), midi(note), 1.6, 0.09 + 0.03 * r.nextDouble());
            }
            // Melody on alternating bars
            if (bar % 2 == 1) {
                int m1 = melody[(bar) % melody.length];
                int m2 = melody[(bar + 1) % melody.length];
                bell(b, (int) ((barStart + beat) * RATE), midi(m1), 2.2 * beat, 0.11);
                bell(b, (int) ((barStart + 2.5 * beat) * RATE), midi(m2), 2.0 * beat, 0.09);
            }
        }
        if (crackle) {
            for (int i = 0; i < b.length; i++) {
                if (r.nextDouble() < 0.0009) b[i] += (float) ((r.nextDouble() * 2 - 1) * 0.12);
            }
        }
        b = lowpass(b, 0.55);
        return reverb(b);
    }

    private static float[] labTrack() {
        double len = 32;
        float[] b = buf(len);
        Random r = new Random(0x1AB);
        double phase1 = 0, phase2 = 0;
        for (int i = 0; i < b.length; i++) {
            double t = i / RATE;
            double lfo = 0.5 + 0.5 * Math.sin(2 * Math.PI * t / len * 4);
            phase1 += midi(38) / RATE;
            phase2 += midi(38) * 1.005 / RATE;
            double saw = (2 * (phase1 % 1) - 1) + (2 * (phase2 % 1) - 1);
            double hum = 0.05 * Math.sin(2 * Math.PI * 50 * t) + 0.02 * Math.sin(2 * Math.PI * 150 * t);
            b[i] = (float) (0.09 * saw * (0.6 + 0.4 * lfo) + hum);
        }
        b = lowpass(b, 0.06);
        int[] bleeps = {74, 77, 81, 79, 86, 72};
        for (int k = 0; k < 14; k++) {
            double start = (k * 2.27 + r.nextDouble() * 0.6) % (len - 1);
            bell(b, (int) (start * RATE), midi(bleeps[r.nextInt(bleeps.length)]), 0.9, 0.06);
        }
        for (int bar = 0; bar < 8; bar++) {
            pad(b, bar * 4.0, 4.0, midi(bar % 2 == 0 ? 50 : 49), 0.04);
            pad(b, bar * 4.0, 4.0, midi(bar % 2 == 0 ? 57 : 56), 0.03);
        }
        return reverb(b);
    }

    private static float[] tombTrack() {
        double len = 32;
        float[] b = buf(len);
        Random r = new Random(0x70B);
        double lp = 0;
        for (int i = 0; i < b.length; i++) {
            double t = i / RATE;
            double drone = 0.12 * Math.sin(2 * Math.PI * midi(38) * t) + 0.06 * Math.sin(2 * Math.PI * midi(45) * t)
                    + 0.03 * Math.sin(2 * Math.PI * midi(50) * t);
            lp += 0.01 * ((r.nextDouble() * 2 - 1) - lp);
            double wind = lp * (0.6 + 0.4 * Math.sin(2 * Math.PI * t / 8));
            b[i] = (float) (drone * (0.8 + 0.2 * Math.sin(2 * Math.PI * t / 16)) + 0.9 * wind);
        }
        // Frame drum: low thumps on a slow pattern
        double beat = 60 / 60.0;
        boolean[] pattern = {true, false, false, true, false, true, false, false};
        for (int k = 0; k < (int) (len / beat); k++) {
            if (!pattern[k % pattern.length]) continue;
            int start = (int) (k * beat * RATE);
            for (int i = 0; i < 0.5 * RATE && start + i < b.length; i++) {
                double t = i / RATE;
                double f = 70 * Math.exp(-t * 5) + 45;
                b[start + i] += (float) (0.3 * Math.exp(-t * 9) * Math.sin(2 * Math.PI * f * t));
            }
        }
        // Ney-like flute in D Phrygian
        int[] scale = {62, 63, 65, 67, 69, 70, 72, 74};
        int[] phrase = {0, 1, 0, 3, 2, 1, 0, 4, 3, 1, 2, 0};
        double tNote = 4;
        for (int p : phrase) {
            if (tNote > len - 2) break;
            double dur = 1.2 + r.nextDouble() * 1.2;
            flute(b, tNote, dur, midi(scale[p]), 0.07);
            tNote += dur + (r.nextDouble() < 0.3 ? 1.5 : 0.2);
        }
        return reverb(lowpass(b, 0.5));
    }

    // ------------------------------------------------------------------ instruments

    private static void bell(float[] b, int start, double f, double len, double gain) {
        int n = (int) (len * RATE);
        for (int i = 0; i < n; i++) {
            double t = i / RATE;
            double env = Math.exp(-t * 4.5 / len) * Math.min(1, t * 400);
            double v = Math.sin(2 * Math.PI * f * t) + 0.35 * Math.sin(2 * Math.PI * f * 2.76 * t) * Math.exp(-t * 6)
                    + 0.18 * Math.sin(2 * Math.PI * f * 5.4 * t) * Math.exp(-t * 12);
            add(b, start + i, gain * env * v);
        }
    }

    private static void pluck(float[] b, int start, double f, double len, double gain) {
        int n = (int) (len * RATE);
        for (int i = 0; i < n; i++) {
            double t = i / RATE;
            double env = Math.exp(-t * 3.2) * Math.min(1, t * 300);
            double v = Math.sin(2 * Math.PI * f * t) + 0.45 * Math.sin(4 * Math.PI * f * t) * Math.exp(-t * 4)
                    + 0.2 * Math.sin(6 * Math.PI * f * t) * Math.exp(-t * 7);
            add(b, start + i, gain * env * v);
        }
    }

    private static void pad(float[] b, double startSec, double lenSec, double f, double gain) {
        int start = (int) (startSec * RATE);
        int n = (int) (lenSec * RATE);
        for (int i = 0; i < n; i++) {
            double t = i / RATE;
            double env = Math.sin(Math.PI * t / lenSec);
            double v = Math.sin(2 * Math.PI * f * t) + 0.5 * Math.sin(2 * Math.PI * f * 1.003 * t)
                    + 0.25 * Math.sin(2 * Math.PI * f * 2.0 * t);
            add(b, start + i, gain * env * v);
        }
    }

    private static void flute(float[] b, double startSec, double lenSec, double f, double gain) {
        int start = (int) (startSec * RATE);
        int n = (int) (lenSec * RATE);
        double phase = 0;
        Random r = new Random((long) (f * 100));
        for (int i = 0; i < n; i++) {
            double t = i / RATE;
            double vib = 1 + 0.006 * Math.sin(2 * Math.PI * 5.2 * t) * Math.min(1, t * 2);
            phase += f * vib / RATE;
            double env = Math.min(1, t * 5) * Math.min(1, (lenSec - t) * 4);
            double breath = (r.nextDouble() * 2 - 1) * 0.08;
            add(b, start + i, gain * env * (Math.sin(2 * Math.PI * phase) + 0.15 * Math.sin(4 * Math.PI * phase) + breath));
        }
    }

    // ------------------------------------------------------------------ dsp helpers

    private static float[] buf(double seconds) {
        return new float[Math.max(1, (int) (seconds * RATE))];
    }

    /** Adds with wrap-around so music loops seamlessly. */
    private static void add(float[] b, int i, double v) {
        b[Math.floorMod(i, b.length)] += (float) v;
    }

    private static void mix(float[] b, float[] src, int offset) {
        for (int i = 0; i < src.length; i++) add(b, offset + i, src[i]);
    }

    private static double midi(int note) {
        return 440.0 * Math.pow(2, (note - 69) / 12.0);
    }

    private static float[] lowpass(float[] b, double alpha) {
        float[] out = new float[b.length];
        double y = 0;
        // Two passes over a wrapped signal keep the loop point continuous.
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < b.length; i++) {
                y += alpha * (b[i] - y);
                if (pass == 1) out[i] = (float) y;
            }
        }
        return out;
    }

    /** A cheap multi-tap feedback echo for a sense of space. */
    private static float[] reverb(float[] b) {
        float[] out = b.clone();
        int[] taps = {(int) (0.087 * RATE), (int) (0.131 * RATE), (int) (0.197 * RATE), (int) (0.283 * RATE)};
        double[] gains = {0.28, 0.22, 0.17, 0.12};
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < out.length; i++) {
                double acc = 0;
                for (int k = 0; k < taps.length; k++) acc += gains[k] * out[Math.floorMod(i - taps[k], out.length)];
                out[i] = (float) (b[i] + acc * 0.6);
            }
        }
        return out;
    }

    static byte[] toPcm(float[] b) {
        double peak = 1e-6;
        for (float v : b) peak = Math.max(peak, Math.abs(v));
        double scale = 0.85 / peak;
        byte[] out = new byte[b.length * 2];
        for (int i = 0; i < b.length; i++) {
            int s = (int) Math.round(Math.max(-1, Math.min(1, b[i] * scale)) * 32767);
            out[2 * i] = (byte) s;
            out[2 * i + 1] = (byte) (s >> 8);
        }
        return out;
    }
}
