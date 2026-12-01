package nangorblast.core;

/** Observer untuk perubahan {@link GameState}. Dipakai tampilan untuk bereaksi, misalnya layar WIN/LOSE. */
@FunctionalInterface
public interface GameStateListener {
    void onStateChanged(GameState previous, GameState current);
}
