package com.ashgrove.escape.manager;

import com.ashgrove.escape.audio.MusicTrack;
import com.ashgrove.escape.audio.Sfx;
import com.ashgrove.escape.audio.SoundSynth;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Music and sound effects with independent volumes. All work happens on a dedicated audio thread,
 * so calls from the UI never block. If no audio device exists, the manager silently disables itself.
 * Optional WAV overrides are loaded from {@code assets/audio/<name>.wav} (working directory) or the
 * classpath {@code /audio/<name>.wav}; otherwise sounds are synthesised.
 */
public final class AudioManager implements AutoCloseable {
    private static final Logger LOG = Logger.getLogger(AudioManager.class.getName());
    private static final AudioFormat FORMAT = new AudioFormat(SoundSynth.RATE, 16, 1, true, false);
    private static final int SFX_VOICES = 3;

    private static final Map<Sfx, Double> BASE_GAIN = new EnumMap<>(Sfx.class);

    static {
        for (Sfx s : Sfx.values()) BASE_GAIN.put(s, 0.8);
        BASE_GAIN.put(Sfx.HOVER, 0.18);
        BASE_GAIN.put(Sfx.TICK, 0.45);
        BASE_GAIN.put(Sfx.DIAL, 0.35);
        BASE_GAIN.put(Sfx.TYPE, 0.3);
        BASE_GAIN.put(Sfx.CLICK, 0.45);
        BASE_GAIN.put(Sfx.PAGE, 0.5);
        BASE_GAIN.put(Sfx.SLIDE, 0.5);
        BASE_GAIN.put(Sfx.WIRE, 0.5);
    }

    private final ScheduledExecutorService audioThread = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "audio");
        t.setDaemon(true);
        return t;
    });
    private final Map<Sfx, Clip[]> sfxClips = new EnumMap<>(Sfx.class);
    private final Map<Sfx, Integer> nextVoice = new EnumMap<>(Sfx.class);
    private final Map<MusicTrack, byte[]> musicCache = new EnumMap<>(MusicTrack.class);

    private volatile boolean enabled = true;
    private volatile double musicVolume = 0.55;
    private volatile double sfxVolume = 0.8;
    private volatile boolean muted;
    private Clip musicClip;
    private MusicTrack currentTrack;
    private long musicGeneration;

    public AudioManager() {
        audioThread.execute(this::init);
    }

    private void init() {
        try {
            if (AudioSystem.getMixerInfo().length == 0) throw new IllegalStateException("no mixers");
            for (Sfx s : Sfx.values()) {
                byte[] data = loadOverride(s.name().toLowerCase());
                if (data == null) data = SoundSynth.sfx(s);
                Clip[] voices = new Clip[SFX_VOICES];
                for (int v = 0; v < SFX_VOICES; v++) {
                    voices[v] = AudioSystem.getClip();
                    voices[v].open(FORMAT, data, 0, data.length);
                }
                sfxClips.put(s, voices);
                nextVoice.put(s, 0);
            }
            LOG.info("Audio ready");
        } catch (Exception | LinkageError e) {
            enabled = false;
            LOG.log(Level.WARNING, "Audio unavailable, continuing silently: " + e);
        }
    }

    public boolean isEnabled() { return enabled; }

    public void setMusicVolume(double v) {
        musicVolume = clamp(v);
        audioThread.execute(() -> applyGain(musicClip, effectiveMusic()));
    }

    public void setSfxVolume(double v) { sfxVolume = clamp(v); }

    public void setMuted(boolean m) {
        muted = m;
        audioThread.execute(() -> applyGain(musicClip, effectiveMusic()));
    }

    public boolean isMuted() { return muted; }

    public void play(Sfx s) {
        if (!enabled || muted || sfxVolume <= 0.001) return;
        audioThread.execute(() -> {
            Clip[] voices = sfxClips.get(s);
            if (voices == null) return;
            int v = nextVoice.getOrDefault(s, 0);
            nextVoice.put(s, (v + 1) % voices.length);
            Clip c = voices[v];
            try {
                c.stop();
                c.setFramePosition(0);
                applyGain(c, sfxVolume * BASE_GAIN.get(s));
                c.start();
            } catch (RuntimeException e) {
                LOG.log(Level.FINE, "sfx failed", e);
            }
        });
    }

    /** Crossfades to a music track; does nothing if it is already playing. */
    public void playMusic(MusicTrack track) {
        if (!enabled) return;
        audioThread.execute(() -> {
            if (track == currentTrack && musicClip != null) return;
            currentTrack = track;
            long gen = ++musicGeneration;
            Clip old = musicClip;
            musicClip = null;
            fadeOut(old);
            try {
                byte[] data = musicCache.computeIfAbsent(track, t -> {
                    byte[] o = loadOverride("music_" + t.id());
                    return o != null ? o : SoundSynth.music(t);
                });
                if (gen != musicGeneration || !enabled) return;
                Clip c = AudioSystem.getClip();
                c.open(FORMAT, data, 0, data.length);
                applyGain(c, 0);
                c.loop(Clip.LOOP_CONTINUOUSLY);
                musicClip = c;
                fadeIn(c, gen);
            } catch (Exception | LinkageError e) {
                LOG.log(Level.WARNING, "Music failed: " + e);
            }
        });
    }

    public void stopMusic() {
        audioThread.execute(() -> {
            musicGeneration++;
            currentTrack = null;
            fadeOut(musicClip);
            musicClip = null;
        });
    }

    private void fadeIn(Clip c, long gen) {
        for (int step = 1; step <= 20; step++) {
            final double f = step / 20.0;
            audioThread.schedule(() -> {
                if (gen == musicGeneration && c == musicClip) applyGain(c, effectiveMusic() * f);
            }, step * 60L, TimeUnit.MILLISECONDS);
        }
    }

    private void fadeOut(Clip c) {
        if (c == null) return;
        double start = effectiveMusic();
        for (int step = 1; step <= 10; step++) {
            final double f = 1 - step / 10.0;
            final boolean last = step == 10;
            audioThread.schedule(() -> {
                applyGain(c, start * f);
                if (last) {
                    c.stop();
                    c.close();
                }
            }, step * 50L, TimeUnit.MILLISECONDS);
        }
    }

    private double effectiveMusic() {
        return muted ? 0 : musicVolume;
    }

    private static void applyGain(Clip c, double linear) {
        if (c == null || !c.isOpen()) return;
        try {
            if (c.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl g = (FloatControl) c.getControl(FloatControl.Type.MASTER_GAIN);
                double db = linear <= 0.0001 ? g.getMinimum() : 20 * Math.log10(linear);
                g.setValue((float) Math.max(g.getMinimum(), Math.min(g.getMaximum(), db)));
            }
        } catch (RuntimeException e) {
            LOG.log(Level.FINE, "gain failed", e);
        }
    }

    /** Loads an optional WAV override converted to the game's format; returns null if absent or unusable. */
    private static byte[] loadOverride(String name) {
        try {
            Path p = Path.of("assets", "audio", name + ".wav");
            InputStream raw = Files.isReadable(p) ? Files.newInputStream(p)
                    : AudioManager.class.getResourceAsStream("/audio/" + name + ".wav");
            if (raw == null) return null;
            try (AudioInputStream in = AudioSystem.getAudioInputStream(new BufferedInputStream(raw));
                 AudioInputStream conv = AudioSystem.getAudioInputStream(FORMAT, in)) {
                return conv.readAllBytes();
            }
        } catch (Exception e) {
            LOG.log(Level.WARNING, "Ignoring unusable audio asset " + name + ": " + e.getMessage());
            return null;
        }
    }

    private static double clamp(double v) {
        return Double.isNaN(v) ? 0 : Math.max(0, Math.min(1, v));
    }

    @Override
    public void close() {
        audioThread.execute(() -> {
            if (musicClip != null) musicClip.close();
            sfxClips.values().forEach(vs -> {
                for (Clip c : vs) c.close();
            });
        });
        audioThread.shutdown();
    }
}
