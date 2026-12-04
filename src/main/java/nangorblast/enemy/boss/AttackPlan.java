package nangorblast.enemy.boss;

import java.util.List;
import java.util.Set;

import nangorblast.common.Direction;
import nangorblast.common.Position;

public final class AttackPlan {

    private final AttackPattern pattern;
    private final Direction direction;
    private final Position target;
    private final Set<Position> warningTiles;
    private volatile Set<Position> hitTiles;
    private List<List<Position>> paths = List.of();
    private boolean playerHit;

    public AttackPlan(AttackPattern pattern, Direction direction, Position target, Set<Position> tiles) {
        this.pattern = pattern;
        this.direction = direction;
        this.target = target;
        this.warningTiles = Set.copyOf(tiles);
        this.hitTiles = this.warningTiles;
    }

    public AttackPattern pattern() { return pattern; }

    public Direction direction() { return direction; }

    public Position target() { return target; }

    public Set<Position> warningTiles() { return warningTiles; }

    public Set<Position> hitTiles() { return hitTiles; }

    void setHitTiles(Set<Position> tiles) { this.hitTiles = Set.copyOf(tiles); }

    List<List<Position>> paths() { return paths; }

    AttackPlan withPaths(List<List<Position>> p) {
        this.paths = p.stream().map(List::copyOf).toList();
        return this;
    }

    boolean isPlayerHit() { return playerHit; }

    void markPlayerHit() { this.playerHit = true; }
}
