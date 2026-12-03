package nangorblast.flow.gui;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.logging.Logger;

import javax.sound.midi.InvalidMidiDataException;
import javax.sound.midi.MetaMessage;
import javax.sound.midi.MidiEvent;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.MidiUnavailableException;
import javax.sound.midi.Sequence;
import javax.sound.midi.Sequencer;
import javax.sound.midi.ShortMessage;
import javax.sound.midi.Track;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

final class GameMusic {

    enum Tune { LOBBY, THEME, WIN, LOSE }

    private static final Logger LOG = Logger.getLogger(GameMusic.class.getName());
    private static final float SONG_GAIN_DB = -6f;
    private static final double PAUSE_VOLUME = 0.45;
    private static final int PPQ = 4;
    private static final int EIGHTH = PPQ / 2;
    private static final int BAR = PPQ * 4;
    private static final int MELODY = 0;
    private static final int BASS = 1;
    private static final int PAD = 2;
    private static final int DRUMS = 9;

    private static final int[][] THEME_MELODY = {
        {67, 2}, {70, 1}, {74, 1}, {79, 2}, {77, 1}, {74, 1},
        {75, 2}, {74, 1}, {72, 1}, {70, 2}, {69, 2},
        {70, 1}, {72, 1}, {74, 2}, {77, 1}, {75, 1}, {74, 2},
        {72, 2}, {69, 1}, {65, 1}, {67, 4},
        {74, 1}, {74, 1}, {79, 2}, {77, 1}, {75, 1}, {74, 1}, {72, 1},
        {70, 2}, {72, 1}, {74, 1}, {75, 2}, {74, 2},
        {72, 1}, {70, 1}, {69, 1}, {70, 1}, {72, 2}, {69, 1}, {65, 1},
        {67, 6}, {0, 2},
    };

    private static final int[][] THEME_BASS = {
        {43, 50, 43, 50}, {39, 46, 39, 46}, {34, 41, 34, 41}, {41, 48, 43, 50},
        {43, 50, 43, 50}, {39, 46, 39, 46}, {48, 43, 41, 48}, {43, 50, 43, 50},
    };

    private static final int[][] LOBBY_MELODY = {
        {69, 2}, {72, 1}, {76, 1}, {74, 2},
        {72, 2}, {71, 1}, {69, 1}, {67, 2},
        {65, 2}, {69, 1}, {72, 1}, {71, 2},
        {64, 6},
        {69, 1}, {71, 1}, {72, 2}, {76, 2},
        {79, 2}, {77, 1}, {76, 1}, {74, 2},
        {72, 2}, {74, 1}, {71, 1}, {67, 2},
        {69, 6},
    };

    private static final int[][] LOBBY_CHORDS = {
        {45, 57, 60, 64}, {43, 55, 59, 62}, {41, 53, 57, 60}, {40, 52, 56, 59},
        {45, 57, 60, 64}, {38, 50, 53, 57}, {40, 52, 56, 59}, {45, 57, 60, 64},
    };

    private static final int[][] WIN_MELODY = {
        {67, 1}, {71, 1}, {74, 1}, {79, 3}, {74, 1}, {79, 6},
    };

    private static final int[][] LOSE_MELODY = {
        {74, 2}, {72, 2}, {70, 2}, {69, 2}, {67, 8},
    };

    private final Song lobbySong = new Song(Path.of("config", "music", "island-town-afternoon.wav"));
    private final Song gameSong = new Song(Path.of("config", "music", "three-sheets-to-the-wind.wav"));
    private final Song winSong = new Song(Path.of("config", "music", "success-fanfare-trumpets.wav"));
    private final Song loseSong = new Song(Path.of("config", "music", "sad-trombone.wav"));
    private final List<Song> songs = List.of(lobbySong, gameSong, winSong, loseSong);
    private Sequencer sequencer;
    private boolean unavailable;
    private boolean muted;
    private boolean paused;
    private Tune current;

    synchronized void play(Tune tune) {
        paused = false;
        Song song = songFor(tune);
        if (song != null && song.ready()) {
            stopMidi();
            stopSongsExcept(song);
            song.volume(1.0);
            boolean fresh = tune != current;
            if (fresh) {
                song.rewind();
            }
            current = tune;
            if (muted) {
                return;
            }
            if (loops(tune)) {
                song.loop();
            } else if (fresh) {
                song.once();
            }
            return;
        }
        stopSongsExcept(null);
        if (!ready()) {
            return;
        }
        if (tune == current) {
            if (!muted && !sequencer.isRunning() && loops(tune)) {
                sequencer.start();
            }
            return;
        }
        try {
            sequencer.stop();
            sequencer.setSequence(build(tune));
            sequencer.setLoopCount(loops(tune) ? Sequencer.LOOP_CONTINUOUSLY : 0);
            sequencer.setTickPosition(0);
            current = tune;
            if (!muted) {
                sequencer.start();
            }
        } catch (InvalidMidiDataException e) {
            LOG.warning("Musik gagal disiapkan: " + e.getMessage());
        }
    }

    synchronized void pause() {
        stopMidi();
        gameSong.stop();
        if (current == Tune.THEME && lobbySong.ready()) {
            paused = true;
            lobbySong.volume(PAUSE_VOLUME);
            if (!muted) {
                lobbySong.loop();
            }
        }
    }

    synchronized boolean isMuted() {
        return muted;
    }

    synchronized void toggleMute() {
        muted = !muted;
        if (muted) {
            stopMidi();
            stopSongsExcept(null);
            return;
        }
        if (paused) {
            lobbySong.loop();
            return;
        }
        Song song = songFor(current);
        if (song != null && song.ready() && loops(current)) {
            song.loop();
        } else if (sequencer != null && loops(current)) {
            sequencer.start();
        }
    }

    synchronized void close() {
        songs.forEach(Song::close);
        if (sequencer != null) {
            sequencer.close();
            sequencer = null;
        }
        unavailable = true;
    }

    private Song songFor(Tune tune) {
        if (tune == null) {
            return null;
        }
        return switch (tune) {
            case LOBBY -> lobbySong;
            case THEME -> gameSong;
            case WIN -> winSong;
            case LOSE -> loseSong;
        };
    }

    private void stopSongsExcept(Song keep) {
        for (Song s : songs) {
            if (s != keep) {
                s.stop();
            }
        }
    }

    private void stopMidi() {
        if (sequencer != null && sequencer.isRunning()) {
            sequencer.stop();
        }
    }

    private static boolean loops(Tune tune) {
        return tune == Tune.LOBBY || tune == Tune.THEME;
    }

    private boolean ready() {
        if (sequencer != null) {
            return true;
        }
        if (unavailable) {
            return false;
        }
        try {
            sequencer = MidiSystem.getSequencer();
            sequencer.open();
            return true;
        } catch (MidiUnavailableException | RuntimeException e) {
            unavailable = true;
            sequencer = null;
            LOG.warning("Musik tidak tersedia: " + e.getMessage());
            return false;
        }
    }

    private static Sequence build(Tune tune) throws InvalidMidiDataException {
        Sequence seq = new Sequence(Sequence.PPQ, PPQ);
        Track track = seq.createTrack();
        switch (tune) {
            case LOBBY -> {
                tempo(track, 96);
                setup(track, MELODY, 79, 95);
                setup(track, BASS, 46, 85);
                setup(track, PAD, 48, 55);
                long end = melody(track, MELODY, LOBBY_MELODY, 0, 90);
                int bar = PPQ * 3;
                for (int i = 0; i < LOBBY_CHORDS.length; i++) {
                    long start = (long) i * bar;
                    int[] c = LOBBY_CHORDS[i];
                    note(track, BASS, c[0], start, PPQ - 1, 85);
                    note(track, BASS, c[1] + 7, start + PPQ, PPQ - 1, 65);
                    note(track, BASS, c[2], start + 2L * PPQ, PPQ - 1, 65);
                    for (int k = 1; k < c.length; k++) {
                        note(track, PAD, c[k] - 12, start, bar - 1, 50);
                    }
                }
                track.add(new MidiEvent(new ShortMessage(ShortMessage.CONTROL_CHANGE, MELODY, 123, 0), end));
            }
            case THEME -> {
                tempo(track, 132);
                setup(track, MELODY, 21, 95);
                setup(track, BASS, 32, 90);
                setup(track, DRUMS, 0, 70);
                long end = melody(track, MELODY, THEME_MELODY, 0, 100);
                for (int bar = 0; bar < THEME_BASS.length; bar++) {
                    for (int beat = 0; beat < 4; beat++) {
                        note(track, BASS, THEME_BASS[bar][beat], (long) bar * BAR + (long) beat * PPQ, PPQ - 1, 90);
                    }
                    drumBar(track, (long) bar * BAR);
                }
                track.add(new MidiEvent(new ShortMessage(ShortMessage.CONTROL_CHANGE, MELODY, 123, 0), end));
            }
            case WIN -> {
                tempo(track, 150);
                setup(track, MELODY, 56, 100);
                melody(track, MELODY, WIN_MELODY, 0, 110);
            }
            case LOSE -> {
                tempo(track, 90);
                setup(track, MELODY, 57, 100);
                melody(track, MELODY, LOSE_MELODY, 0, 100);
            }
        }
        return seq;
    }

    private static long melody(Track track, int channel, int[][] notes, long start, int velocity)
            throws InvalidMidiDataException {
        long t = start;
        for (int[] n : notes) {
            long length = (long) n[1] * EIGHTH;
            if (n[0] > 0) {
                note(track, channel, n[0], t, length - 1, velocity);
            }
            t += length;
        }
        return t;
    }

    private static void drumBar(Track track, long start) throws InvalidMidiDataException {
        for (int beat = 0; beat < 4; beat++) {
            long t = start + (long) beat * PPQ;
            note(track, DRUMS, beat % 2 == 0 ? 36 : 38, t, 1, beat % 2 == 0 ? 90 : 70);
            note(track, DRUMS, 42, t, 1, 45);
            note(track, DRUMS, 42, t + EIGHTH, 1, 35);
        }
    }

    private static void note(Track track, int channel, int pitch, long tick, long length, int velocity)
            throws InvalidMidiDataException {
        track.add(new MidiEvent(new ShortMessage(ShortMessage.NOTE_ON, channel, pitch, velocity), tick));
        track.add(new MidiEvent(new ShortMessage(ShortMessage.NOTE_OFF, channel, pitch, 0), tick + Math.max(1, length)));
    }

    private static void setup(Track track, int channel, int program, int volume) throws InvalidMidiDataException {
        if (channel != DRUMS) {
            track.add(new MidiEvent(new ShortMessage(ShortMessage.PROGRAM_CHANGE, channel, program, 0), 0));
        }
        track.add(new MidiEvent(new ShortMessage(ShortMessage.CONTROL_CHANGE, channel, 7, volume), 0));
    }

    private static void tempo(Track track, int bpm) throws InvalidMidiDataException {
        int micros = 60_000_000 / bpm;
        byte[] data = {(byte) (micros >> 16), (byte) (micros >> 8), (byte) micros};
        track.add(new MidiEvent(new MetaMessage(0x51, data, data.length), 0));
    }
    private static final class Song {
        private final Path path;
        private Clip clip;
        private FloatControl gain;
        private boolean failed;

        Song(Path path) {
            this.path = path;
        }

        boolean ready() {
            if (clip != null) {
                return true;
            }
            if (failed || !Files.exists(path)) {
                failed = true;
                return false;
            }
            try (AudioInputStream raw = AudioSystem.getAudioInputStream(path.toFile())) {
                AudioFormat in = raw.getFormat();
                AudioFormat pcm = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, in.getSampleRate(), 16,
                        in.getChannels(), in.getChannels() * 2, in.getSampleRate(), false);
                try (AudioInputStream decoded = AudioSystem.getAudioInputStream(pcm, raw)) {
                    Clip c = AudioSystem.getClip();
                    c.open(decoded);
                    if (c.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                        gain = (FloatControl) c.getControl(FloatControl.Type.MASTER_GAIN);
                    }
                    clip = c;
                    volume(1.0);
                    return true;
                }
            } catch (IOException | UnsupportedAudioFileException | LineUnavailableException | RuntimeException e) {
                failed = true;
                LOG.warning("Lagu " + path.getFileName() + " tidak bisa diputar: " + e.getMessage());
                return false;
            }
        }

        void volume(double fraction) {
            if (gain != null) {
                float db = SONG_GAIN_DB + (float) (20 * Math.log10(Math.max(0.01, fraction)));
                gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), db)));
            }
        }

        void loop() {
            if (clip != null && !clip.isRunning()) {
                clip.loop(Clip.LOOP_CONTINUOUSLY);
            }
        }

        void once() {
            if (clip != null) {
                clip.setFramePosition(0);
                clip.start();
            }
        }

        void stop() {
            if (clip != null) {
                clip.stop();
            }
        }

        void rewind() {
            if (clip != null) {
                clip.setFramePosition(0);
            }
        }

        void close() {
            if (clip != null) {
                clip.close();
                clip = null;
            }
            failed = true;
        }
    }
}
