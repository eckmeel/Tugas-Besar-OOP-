package nangorblast.core;

import java.util.Objects;

/**
 * Perintah dari salah satu pemain. {@code player} 0 = Player 1, 1 = Player 2
 * (bonus B04 Local Multiplayer). Pada mode satu pemain selalu 0.
 */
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
