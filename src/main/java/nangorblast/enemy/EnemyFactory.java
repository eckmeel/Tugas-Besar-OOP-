package nangorblast.enemy;

import java.util.List;

import nangorblast.common.Position;
import nangorblast.enemy.boss.Boss;
import nangorblast.enemy.boss.Cerberus;
import nangorblast.enemy.boss.Draco;
import nangorblast.enemy.boss.Hades;
import nangorblast.enemy.boss.Leviathan;
import nangorblast.enemy.boss.Mantis;
import nangorblast.enemy.normal.ChaseEnemy;
import nangorblast.enemy.normal.NormalEnemy;
import nangorblast.enemy.normal.PatrolEnemy;
import nangorblast.enemy.normal.PatrolPath;

public final class EnemyFactory {

    public enum Behavior { PATROL, CHASE }

    private EnemyFactory() { }

    public static NormalEnemy normal(Behavior behavior, Position spawn, List<Position> patrolWaypoints) {
        PatrolPath path = new PatrolPath(patrolWaypoints);
        return switch (behavior) {
            case PATROL -> new PatrolEnemy(spawn, path);
            case CHASE -> new ChaseEnemy(spawn, path);
        };
    }

    public static Boss boss(BossType type, Position spawn) {
        return switch (type) {
            case DRACO -> new Draco(spawn);
            case LEVIATHAN -> new Leviathan(spawn);
            case HADES -> new Hades(spawn);
            case MANTIS -> new Mantis(spawn);
            case CERBERUS -> new Cerberus(spawn);
        };
    }
}
