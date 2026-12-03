package nangorblast.core;

import java.util.List;
import java.util.function.Consumer;

import nangorblast.core.exception.GameInitException;
public interface GameWorld {

    void initialize() throws GameInitException;

    default void setDifficulty(Difficulty difficulty) { }

    void reset();

    void handle(GameCommand command);

    default void handle(PlayerCommand command) {
        if (command.player() == 0) {
            handle(command.command());
        }
    }

    void update(double dt);

    List<TickLoop> backgroundLoops();

    void addEventListener(GameEventListener listener);

    default void addSoundListener(Consumer<SoundCue> listener) { }

    default int bossHealth() {
        return -1;
    }

    default int bossMaxHealth() {
        return 0;
    }

    default boolean bossVulnerable() {
        return false;
    }

    int playerLives();

    default int playerCount() {
        return 1;
    }

    default int playerLives(int index) {
        return playerLives();
    }

    default String selectedBombLabel(int index) {
        return selectedBombLabel();
    }

    default boolean isWinConditionMet() {
        return allEnemiesDefeated() && isPlayerAtExit();
    }

    boolean isPlayerAtExit();

    boolean allEnemiesDefeated();

    List<String> mapLines();

    String selectedBombLabel();
}
