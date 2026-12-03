package nangorblast.core;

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
