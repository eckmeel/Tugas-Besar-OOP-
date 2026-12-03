package nangorblast.enemy.normal;

import java.util.List;

import nangorblast.common.Position;

public class Hatchling extends ChaseEnemy {

    public Hatchling(Position spawn) {
        super(spawn, new PatrolPath(List.of(spawn)), DEFAULT_SPEED, Integer.MAX_VALUE);
    }
}
