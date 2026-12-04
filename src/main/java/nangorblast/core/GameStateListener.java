package nangorblast.core;

@FunctionalInterface
public interface GameStateListener {
    void onStateChanged(GameState previous, GameState current);
}
