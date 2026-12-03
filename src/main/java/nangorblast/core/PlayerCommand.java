package nangorblast.core;

import java.util.Objects;

public record PlayerCommand(int player, GameCommand command) {

    public PlayerCommand {
        if (player < 0) {
            throw new IllegalArgumentException("Indeks player tidak boleh negatif: " + player);
        }
        Objects.requireNonNull(command, "command");
    }

    public static PlayerCommand of(GameCommand command) {
        return new PlayerCommand(0, command);
    }
}
