package nangorblast.enemy;

import java.util.Collection;
import java.util.Random;

import nangorblast.common.Position;

public interface EnemyContext {

    int width();

    int height();

    default boolean inBounds(Position p) {
        return p.x() >= 0 && p.y() >= 0 && p.x() < width() && p.y() < height();
    }


    boolean isWalkable(Position p);

    boolean isSolid(Position p);

    default boolean isInArena(Position p) {
        return inBounds(p);
    }

    Position playerPosition();

    default Position nearestPlayer(Position from) {
        return playerPosition();
    }

    default boolean damagePlayersAt(Collection<Position> tiles, String source) {
        if (tiles.contains(playerPosition())) {
            damagePlayer(source);
            return true;
        }
        return false;
    }

    void damagePlayer(String source);

    boolean isOccupiedByEnemy(Position p, Enemy except);

    Random random();
}
