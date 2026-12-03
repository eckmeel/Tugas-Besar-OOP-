package nangorblast.flow;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import nangorblast.core.GameCommand;
import nangorblast.core.PlayerCommand;

/**
 * Pemetaan tombol keyboard ke perintah pemain (F01.2.3, F02.3).
 * Kalau mau mengganti tombol, cukup ubah di sini.
 *
 * Mode satu pemain: WASD dan panah sama-sama menggerakkan Player 1.
 * Mode Local Multiplayer (B04): setiap pemain punya tombol sendiri yang tidak
 * bertabrakan, sehingga keduanya bisa menekan tombol bersamaan.
 */
public class KeyBindings {

    /** Ringkasan kontrol co-op untuk ditampilkan di layar. */
    public static final List<String> COOP_HELP = List.of(
            "P1: WASD gerak, B/Spasi bomb, N/E/R pilih bomb, Q detonate",
            "P2: panah/IJKL gerak, O/Enter bomb, 7/8/9 pilih bomb, U detonate");

    private final Map<Character, PlayerCommand> characters = new HashMap<>();
    private final Map<Key.Kind, PlayerCommand> specials = new EnumMap<>(Key.Kind.class);

    /** Tombol untuk satu pemain. */
    public KeyBindings() {
        this(1);
    }

    /** @param players 1 atau 2 (B04) */
    public KeyBindings(int players) {
        character(0, 'w', GameCommand.MOVE_UP);
        character(0, 'a', GameCommand.MOVE_LEFT);
        character(0, 's', GameCommand.MOVE_DOWN);
        character(0, 'd', GameCommand.MOVE_RIGHT);
        character(0, 'b', GameCommand.PLACE_BOMB);
        character(0, ' ', GameCommand.PLACE_BOMB);
        character(0, 'n', GameCommand.SELECT_NORMAL_BOMB);
        character(0, 'e', GameCommand.SELECT_PUMPED_BOMB);
        character(0, 'r', GameCommand.SELECT_REMOTE_BOMB);
        character(0, 'q', GameCommand.DETONATE);

        int arrows = players > 1 ? 1 : 0;
        special(arrows, Key.Kind.ARROW_UP, GameCommand.MOVE_UP);
        special(arrows, Key.Kind.ARROW_LEFT, GameCommand.MOVE_LEFT);
        special(arrows, Key.Kind.ARROW_DOWN, GameCommand.MOVE_DOWN);
        special(arrows, Key.Kind.ARROW_RIGHT, GameCommand.MOVE_RIGHT);

        if (players > 1) {
            character(1, 'i', GameCommand.MOVE_UP);
            character(1, 'j', GameCommand.MOVE_LEFT);
            character(1, 'k', GameCommand.MOVE_DOWN);
            character(1, 'l', GameCommand.MOVE_RIGHT);
            character(1, 'o', GameCommand.PLACE_BOMB);
            special(1, Key.Kind.ENTER, GameCommand.PLACE_BOMB);
            character(1, '7', GameCommand.SELECT_NORMAL_BOMB);
            character(1, '8', GameCommand.SELECT_PUMPED_BOMB);
            character(1, '9', GameCommand.SELECT_REMOTE_BOMB);
            character(1, 'u', GameCommand.DETONATE);
        }
    }

    private void character(int player, char c, GameCommand command) {
        characters.put(c, new PlayerCommand(player, command));
    }

    private void special(int player, Key.Kind kind, GameCommand command) {
        specials.put(kind, new PlayerCommand(player, command));
    }

    /** Perintah milik pemain mana pun untuk tombol tersebut. */
    public Optional<PlayerCommand> actionFor(Key key) {
        if (key.kind() == Key.Kind.CHARACTER) {
            return Optional.ofNullable(characters.get(key.character()));
        }
        return Optional.ofNullable(specials.get(key.kind()));
    }

    /** Perintah Player 1 saja (dipertahankan untuk kode lama). */
    public Optional<GameCommand> commandFor(Key key) {
        return actionFor(key).filter(a -> a.player() == 0).map(PlayerCommand::command);
    }

    /** Tombol untuk menjeda permainan: P atau Esc. */
    public boolean isPause(Key key) {
        return key.is('p') || key.kind() == Key.Kind.ESCAPE;
    }
}
