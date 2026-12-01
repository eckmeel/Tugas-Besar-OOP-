package nangorblast.core;

/** Konstanta permainan dari spesifikasi. */
public final class GameConfig {

    /** Timer awal permainan dalam detik (F00.2). */
    public static final int INITIAL_TIME_SECONDS = 300;

    /** Jeda antar tick game loop dalam milidetik (20 tick per detik). */
    public static final long GAME_TICK_MILLIS = 50;

    private GameConfig() { }
}
