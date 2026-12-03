package nangorblast.core;

import java.util.Optional;

import nangorblast.common.Direction;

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

    public Optional<Direction> direction() {
        return Optional.ofNullable(direction);
    }

    public boolean isMove() {
        return direction != null;
    }
}
