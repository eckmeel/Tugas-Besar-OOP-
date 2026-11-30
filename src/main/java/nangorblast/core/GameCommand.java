package nangorblast.core;

import java.util.Optional;

import nangorblast.common.Direction;

/**
 * Perintah pemain selama permainan berlangsung (F09.3 User Input).
 *
 * InputHandler menerjemahkan tombol keyboard menjadi GameCommand, lalu
 * GameManager meneruskannya ke {@link GameWorld#handle(GameCommand)}.
 * Dengan begitu modul Player/Bomb tidak perlu tahu tombol apa yang ditekan.
 */
public enum GameCommand {
    MOVE_UP(Direction.UP),
    MOVE_DOWN(Direction.DOWN),
    MOVE_LEFT(Direction.LEFT),
    MOVE_RIGHT(Direction.RIGHT),
    PLACE_BOMB(null),
    SELECT_NORMAL_BOMB(null),
    SELECT_PUMPED_BOMB(null),
    SELECT_REMOTE_BOMB(null),
    DETONATE(null);

    private final Direction direction;

    GameCommand(Direction direction) {
        this.direction = direction;
    }

    /** Arah gerak, hanya ada untuk perintah MOVE_*. */
    public Optional<Direction> direction() {
        return Optional.ofNullable(direction);
    }

    public boolean isMove() {
        return direction != null;
    }
}
