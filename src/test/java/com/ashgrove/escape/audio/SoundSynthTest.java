package com.ashgrove.escape.audio;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SoundSynthTest {
    @Test
    void everyEffectRendersNonSilentPcm() {
        for (Sfx s : Sfx.values()) {
            byte[] pcm = SoundSynth.sfx(s);
            assertTrue(pcm.length > 200, s + " too short");
            assertEquals(0, pcm.length % 2, s + " must be 16-bit");
            assertTrue(peak(pcm) > 10_000, s + " is silent");
        }
    }

    @Test
    void musicLoopsAreLongAndAudible() {
        for (MusicTrack t : MusicTrack.values()) {
            byte[] pcm = SoundSynth.music(t);
            double seconds = pcm.length / 2.0 / SoundSynth.RATE;
            assertTrue(seconds > 20, t + " loop is only " + seconds + "s");
            assertTrue(peak(pcm) > 10_000, t + " is silent");
        }
    }

    private static int peak(byte[] pcm) {
        int peak = 0;
        for (int i = 0; i < pcm.length; i += 2) {
            int v = (short) ((pcm[i] & 0xff) | (pcm[i + 1] << 8));
            peak = Math.max(peak, Math.abs(v));
        }
        return peak;
    }
}
