package nangorblast.flow;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import nangorblast.core.GameCommand;

/**
 * Pemetaan tombol keyboard ke {@link GameCommand} (F01.2.3, F02.3).
 * Kalau mau mengganti tombol, cukup ubah di sini.
 */
public class KeyBindings {

    private final Map<Character, GameCommand> characters = new HashMap<>();
    private final Map<Key.Kind, GameCommand> specials = new EnumMap<>(Key.Kind.class);

    public KeyBindings() {
        characters.put('w', GameCommand.MOVE_UP);
        characters.put('a', GameCommand.MOVE_LEFT);
        characters.put('s', GameCommand.MOVE_DOWN);
        characters.put('d', GameCommand.MOVE_RIGHT);
        characters.put('b', GameCommand.PLACE_BOMB);
        characters.put(' ', GameCommand.PLACE_BOMB);
        characters.put('n', GameCommand.SELECT_NORMAL_BOMB);
        characters.put('e', GameCommand.SELECT_PUMPED_BOMB);
        characters.put('r', GameCommand.SELECT_REMOTE_BOMB);
        characters.put('q', GameCommand.DETONATE);

        specials.put(Key.Kind.ARROW_UP, GameCommand.MOVE_UP);
        specials.put(Key.Kind.ARROW_LEFT, GameCommand.MOVE_LEFT);
        specials.put(Key.Kind.ARROW_DOWN, GameCommand.MOVE_DOWN);
        specials.put(Key.Kind.ARROW_RIGHT, GameCommand.MOVE_RIGHT);
    }

    public Optional<GameCommand> commandFor(Key key) {
        if (key.kind() == Key.Kind.CHARACTER) {
            return Optional.ofNullable(characters.get(key.character()));
        }
        return Optional.ofNullable(specials.get(key.kind()));
    }

    /** Tombol untuk menjeda permainan: P atau Esc. */
    public boolean isPause(Key key) {
        return key.is('p') || key.kind() == Key.Kind.ESCAPE;
    }
}
