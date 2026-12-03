package nangorblast.core;

/**
 * Timer permainan. Dimulai dari 300 detik (F00.2) dan hanya berkurang
 * ketika permainan dalam kondisi PLAYING (F09.3, F09.5).
 *
 * Diperbarui oleh thread game-loop dan dibaca oleh thread lain untuk
 * ditampilkan, maka nilainya volatile.
 */
public class GameTimer implements Updatable {

    private volatile int initialSeconds;
    private volatile double remaining;

    public GameTimer(int initialSeconds) {
        this.initialSeconds = initialSeconds;
        this.remaining = initialSeconds;
    }

    @Override
    public void update(double dt) {
        remaining = Math.max(0, remaining - dt);
    }

    /** Sisa waktu dalam detik penuh, dibulatkan ke atas agar 0 hanya muncul saat benar-benar habis. */
    public int secondsLeft() {
        return (int) Math.ceil(remaining);
    }

    public boolean isTimeUp() {
        return remaining <= 0;
    }

    public void setInitialSeconds(int seconds) {
        initialSeconds = seconds;
        remaining = seconds;
    }

    public void reset() {
        remaining = initialSeconds;
    }
}
