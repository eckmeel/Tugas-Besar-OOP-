package nangorblast.flow.gui;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;
import java.util.logging.Logger;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;

import nangorblast.core.SoundCue;

final class SoundEffects {

    static final float RATE = 22050f;
    private static final int POOL = 3;
    private static final Logger LOG = Logger.getLogger(SoundEffects.class.getName());
    private static final AudioFormat FORMAT = new AudioFormat(RATE, 16, 1, true, false);

    private final Map<SoundCue, Clip[]> clips = new EnumMap<>(SoundCue.class);
    private final Map<SoundCue, Integer> next = new EnumMap<>(SoundCue.class);
    private boolean muted;
    private boolean unavailable;

    synchronized void play(SoundCue cue) {
        if (muted || unavailable) {
            return;
        }
        Clip[] pool = clips.get(cue);
        if (pool == null) {
            pool = open(cue);
            if (pool == null) {
                return;
            }
        }
        int i = next.getOrDefault(cue, 0);
        next.put(cue, (i + 1) % pool.length);
        Clip clip = pool[i];
        clip.stop();
        clip.setFramePosition(0);
        clip.start();
    }

    synchronized void setMuted(boolean muted) {
        this.muted = muted;
        if (muted) {
            clips.values().forEach(pool -> {
                for (Clip c : pool) {
                    c.stop();
                }
            });
        }
    }

    synchronized void close() {
        clips.values().forEach(pool -> {
            for (Clip c : pool) {
                c.close();
            }
        });
        clips.clear();
        unavailable = true;
    }

    private Clip[] open(SoundCue cue) {
        byte[] data = toPcm(render(cue));
        Clip[] pool = new Clip[POOL];
        try {
            for (int i = 0; i < POOL; i++) {
                pool[i] = AudioSystem.getClip();
                pool[i].open(FORMAT, data, 0, data.length);
            }
        } catch (LineUnavailableException | IllegalArgumentException e) {
            unavailable = true;
            LOG.warning("Efek suara tidak tersedia: " + e.getMessage());
            return null;
        }
        clips.put(cue, pool);
        return pool;
    }

    static double[] render(SoundCue cue) {
        return switch (cue) {
            case NORMAL_BOMB -> normalBomb();
            case PUMPED_BOMB -> pumpedBomb();
            case REMOTE_BOMB -> remoteBomb();
            case CHEST -> chest();
            case SWITCH_OPEN -> lever(true);
            case SWITCH_CLOSE -> lever(false);
            case WATER -> water();
            case BOSS_SPLASH -> bossSplash();
            case BOSS_SMASH -> bossSmash();
            case BOSS_BUBBLE -> bossBubble();
            case BOSS_TSUNAMI -> bossTsunami();
            case PLAYER_DOWN -> playerDown();
            case ENEMY_DOWN -> enemyDown();
            case BOSS_DOWN -> bossDown();
            case MENU_CLICK -> menuClick();
        };
    }

    private static double[] normalBomb() {
        double[] out = buffer(0.8);
        Random rng = new Random(11);
        addNoise(out, rng, 0, 1800, 0.003, 0.12, 0.9);
        addNoise(out, rng, 0, 400, 0.005, 0.30, 1.0);
        addThump(out, 0, 90, 45, 0.18, 0.9);
        return normalize(out, 0.85);
    }

    private static double[] pumpedBomb() {
        double[] out = buffer(1.5);
        Random rng = new Random(23);
        addNoise(out, rng, 0, 900, 0.004, 0.25, 0.8);
        addNoise(out, rng, 0, 250, 0.010, 0.60, 1.1);
        addThump(out, 0, 70, 30, 0.40, 1.1);
        addNoise(out, rng, 0.12, 1400, 0.003, 0.10, 0.4);
        addThump(out, 0.12, 60, 35, 0.25, 0.5);
        return normalize(out, 0.95);
    }

    private static double[] remoteBomb() {
        double[] out = buffer(0.9);
        Random rng = new Random(37);
        addSquare(out, 0, 0.045, 1400, 0.25);
        addSquare(out, 0.05, 0.045, 2000, 0.25);
        addNoise(out, rng, 0.10, 3500, 0.002, 0.08, 0.8);
        addNoise(out, rng, 0.10, 700, 0.004, 0.22, 0.9);
        addThump(out, 0.10, 110, 55, 0.12, 0.8);
        return normalize(out, 0.85);
    }

    private static double[] chest() {
        double[] out = buffer(0.6);
        Random rng = new Random(41);
        double[] cracks = {0, 0.045, 0.10};
        double[] amps = {1.0, 0.8, 0.6};
        for (int i = 0; i < cracks.length; i++) {
            addBand(out, rng, cracks[i], 600, 2600, 0.018, amps[i]);
        }
        addThump(out, 0, 170, 140, 0.05, 0.5);
        double[] coinTimes = {0.14, 0.20, 0.27, 0.33};
        double[] coinFreqs = {2400, 3100, 2700, 3400};
        for (int i = 0; i < coinTimes.length; i++) {
            addPing(out, coinTimes[i], coinFreqs[i], 0.07, 0.25);
            addPing(out, coinTimes[i], coinFreqs[i] * 2.7, 0.04, 0.08);
        }
        return normalize(out, 0.8);
    }

    private static double[] lever(boolean open) {
        double[] out = buffer(0.4);
        Random rng = new Random(open ? 53 : 59);
        addBand(out, rng, 0, 1500, 5000, 0.006, 0.6);
        addCreak(out, 0.02, 0.18, open ? 520 : 760, open ? 760 : 480, 0.18);
        addBand(out, rng, 0.21, 1200, 4500, 0.006, 0.7);
        addThump(out, 0.21, open ? 160 : 120, open ? 140 : 95, 0.05, 0.8);
        return normalize(out, 0.7);
    }

    private static double[] water() {
        double[] out = buffer(0.5);
        Random rng = new Random(67);
        addNoise(out, rng, 0, 1200, 0.015, 0.12, 0.6);
        double[] times = {0.04, 0.10, 0.17, 0.25};
        for (double t : times) {
            addBubble(out, t, 500 + rng.nextDouble() * 400, 0.35);
        }
        return normalize(out, 0.55);
    }

    private static double[] bossSplash() {
        double[] out = buffer(0.9);
        Random rng = new Random(71);
        addBand(out, rng, 0, 300, 1800, 0.06, 0.5);
        addNoise(out, rng, 0.08, 2200, 0.01, 0.25, 0.9);
        addNoise(out, rng, 0.08, 500, 0.02, 0.35, 0.6);
        addThump(out, 0.08, 80, 50, 0.15, 0.6);
        for (double t : new double[] {0.20, 0.27, 0.36}) {
            addBubble(out, t, 450 + rng.nextDouble() * 300, 0.25);
        }
        return normalize(out, 0.75);
    }

    private static double[] bossSmash() {
        double[] out = buffer(0.9);
        Random rng = new Random(73);
        addBand(out, rng, 0, 800, 3000, 0.03, 0.8);
        addThump(out, 0, 60, 28, 0.30, 1.2);
        addNoise(out, rng, 0, 600, 0.005, 0.20, 0.8);
        addNoise(out, rng, 0.05, 150, 0.05, 0.35, 0.6);
        return normalize(out, 0.85);
    }

    private static double[] bossBubble() {
        double[] out = buffer(0.8);
        Random rng = new Random(79);
        addNoise(out, rng, 0, 700, 0.03, 0.15, 0.3);
        for (int i = 0; i < 7; i++) {
            addBubble(out, 0.04 + i * 0.07 + rng.nextDouble() * 0.02, 250 + rng.nextDouble() * 250, 0.6);
        }
        return normalize(out, 0.7);
    }

    private static double[] bossTsunami() {
        double[] out = buffer(1.8);
        Random rng = new Random(83);
        addNoise(out, rng, 0, 1500, 0.45, 0.55, 0.9);
        addNoise(out, rng, 0, 200, 0.40, 0.70, 0.9);
        addNoise(out, rng, 0.50, 4000, 0.01, 0.30, 0.6);
        addThump(out, 0.50, 70, 40, 0.25, 0.6);
        return normalize(out, 0.85);
    }

    private static double[] playerDown() {
        double[] out = buffer(0.8);
        Random rng = new Random(89);
        addSweep(out, 0, 0.45, 600, 150, 0.45, 9, 18);
        addNoise(out, rng, 0.42, 500, 0.004, 0.08, 0.5);
        addThump(out, 0.42, 140, 80, 0.08, 0.6);
        return normalize(out, 0.75);
    }

    private static double[] enemyDown() {
        double[] out = buffer(0.5);
        Random rng = new Random(97);
        addNoise(out, rng, 0, 1500, 0.003, 0.08, 0.6);
        addSweep(out, 0.02, 0.22, 900, 300, 0.4, 0, 0);
        addPing(out, 0.24, 1800, 0.05, 0.15);
        return normalize(out, 0.7);
    }

    private static double[] bossDown() {
        double[] out = buffer(2.2);
        Random rng = new Random(101);
        addSweep(out, 0, 1.3, 140, 55, 0.8, 6, 10);
        addNoise(out, rng, 0, 600, 0.01, 0.5, 0.9);
        addThump(out, 0, 70, 30, 0.4, 0.9);
        addNoise(out, rng, 0.7, 2200, 0.01, 0.35, 0.6);
        addThump(out, 0.7, 90, 45, 0.2, 0.5);
        return normalize(out, 0.9);
    }

    private static double[] menuClick() {
        double[] out = buffer(0.12);
        Random rng = new Random(103);
        addBand(out, rng, 0, 2000, 6000, 0.004, 0.7);
        addPing(out, 0, 1100, 0.025, 0.6);
        addThump(out, 0, 320, 260, 0.02, 0.4);
        return normalize(out, 0.5);
    }

    private static void addSweep(double[] out, double start, double length, double fromHz, double toHz, double amp,
                                 double vibratoHz, double vibratoDepth) {
        double phase = 0;
        int end = Math.min(out.length, index(start + length));
        for (int i = index(start); i < end; i++) {
            double t = (i - index(start)) / RATE;
            double f = fromHz * Math.pow(toHz / fromHz, t / length) + vibratoDepth * Math.sin(2 * Math.PI * vibratoHz * t);
            phase += 2 * Math.PI * f / RATE;
            double tone = Math.sin(phase) + 0.5 * Math.sin(2 * phase) + 0.25 * Math.sin(3 * phase);
            out[i] += amp * tone * envelope(t, 0.01, length) * Math.min(1, (length - t) / 0.05);
        }
    }

    private static double[] buffer(double seconds) {
        return new double[(int) (seconds * RATE)];
    }

    private static void addNoise(double[] out, Random rng, double start, double cutoff, double attack, double decay,
                                 double amp) {
        double a = alpha(cutoff);
        double y = 0;
        for (int i = index(start); i < out.length; i++) {
            double t = (i - index(start)) / RATE;
            y += a * (rng.nextDouble() * 2 - 1 - y);
            out[i] += amp * y * envelope(t, attack, decay) * 2;
        }
    }

    private static void addBand(double[] out, Random rng, double start, double low, double high, double decay,
                                double amp) {
        double aLow = alpha(low);
        double aHigh = alpha(high);
        double yLow = 0;
        double yHigh = 0;
        int end = Math.min(out.length, index(start + decay * 8));
        for (int i = index(start); i < end; i++) {
            double t = (i - index(start)) / RATE;
            double x = rng.nextDouble() * 2 - 1;
            yLow += aLow * (x - yLow);
            yHigh += aHigh * (x - yHigh);
            out[i] += amp * (yHigh - yLow) * envelope(t, 0.001, decay) * 2;
        }
    }

    private static void addThump(double[] out, double start, double fromHz, double toHz, double decay, double amp) {
        double phase = 0;
        for (int i = index(start); i < out.length; i++) {
            double t = (i - index(start)) / RATE;
            double f = toHz + (fromHz - toHz) * Math.exp(-t / (decay / 2));
            phase += 2 * Math.PI * f / RATE;
            out[i] += amp * Math.sin(phase) * envelope(t, 0.002, decay);
        }
    }

    private static void addSquare(double[] out, double start, double length, double hz, double amp) {
        int end = Math.min(out.length, index(start + length));
        for (int i = index(start); i < end; i++) {
            double t = (i - index(start)) / RATE;
            out[i] += amp * Math.signum(Math.sin(2 * Math.PI * hz * t)) * envelope(t, 0.002, length);
        }
    }

    private static void addPing(double[] out, double start, double hz, double decay, double amp) {
        for (int i = index(start); i < out.length; i++) {
            double t = (i - index(start)) / RATE;
            out[i] += amp * Math.sin(2 * Math.PI * hz * t) * envelope(t, 0.001, decay);
        }
    }

    private static void addCreak(double[] out, double start, double length, double fromHz, double toHz, double amp) {
        double phase = 0;
        int end = Math.min(out.length, index(start + length));
        for (int i = index(start); i < end; i++) {
            double t = (i - index(start)) / RATE;
            double f = fromHz + (toHz - fromHz) * (t / length) + 25 * Math.sin(2 * Math.PI * 30 * t);
            phase += 2 * Math.PI * f / RATE;
            double fade = Math.sin(Math.PI * t / length);
            out[i] += amp * (Math.sin(phase) + 0.4 * Math.sin(phase * 2)) * fade;
        }
    }

    private static void addBubble(double[] out, double start, double hz, double amp) {
        double phase = 0;
        int end = Math.min(out.length, index(start + 0.06));
        for (int i = index(start); i < end; i++) {
            double t = (i - index(start)) / RATE;
            double f = hz * (1 + 0.6 * Math.min(1, t / 0.025));
            phase += 2 * Math.PI * f / RATE;
            out[i] += amp * Math.sin(phase) * envelope(t, 0.002, 0.02);
        }
    }

    private static double envelope(double t, double attack, double decay) {
        double rise = t < attack ? t / attack : 1;
        return rise * Math.exp(-Math.max(0, t - attack) / decay);
    }

    private static double alpha(double cutoff) {
        return 1 - Math.exp(-2 * Math.PI * cutoff / RATE);
    }

    private static int index(double seconds) {
        return (int) (seconds * RATE);
    }

    private static double[] normalize(double[] x, double peak) {
        double max = 1e-9;
        for (double v : x) {
            max = Math.max(max, Math.abs(v));
        }
        int fade = (int) (0.02 * RATE);
        for (int i = 0; i < x.length; i++) {
            x[i] = x[i] / max * peak;
            int left = x.length - 1 - i;
            if (left < fade) {
                x[i] *= left / (double) fade;
            }
        }
        return x;
    }

    static byte[] toPcm(double[] samples) {
        byte[] data = new byte[samples.length * 2];
        for (int i = 0; i < samples.length; i++) {
            int v = (int) Math.round(Math.max(-1, Math.min(1, samples[i])) * 32767);
            data[2 * i] = (byte) v;
            data[2 * i + 1] = (byte) (v >> 8);
        }
        return data;
    }
}
