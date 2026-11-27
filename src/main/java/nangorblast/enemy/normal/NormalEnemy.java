package nangorblast.enemy.normal;

import java.util.Optional;

import nangorblast.common.Direction;
import nangorblast.common.Position;
import nangorblast.enemy.Enemy;
import nangorblast.enemy.EnemyContext;
import nangorblast.enemy.Pathfinder;

/**
 * Normal Enemy: 1 health, 100 skor, selalu menerima damage dari Explosion.
 */
public abstract class NormalEnemy extends Enemy {

    public static final int HEALTH = 1;
    public static final int SCORE = 100;
    /** Kecepatan default dalam tile per detik. */
    public static final double DEFAULT_SPEED = 2.0;

    protected final PatrolPath patrolPath;

    protected NormalEnemy(Position spawn, PatrolPath patrolPath, double speed) {
        super(spawn, HEALTH, speed, SCORE);
        this.patrolPath = patrolPath;
    }

    @Override
    public char symbol() {
        return 'E';
    }

    /** Satu langkah mengikuti jalur patrol. */
    protected void patrolStep(EnemyContext ctx) {
        if (position.equals(patrolPath.current())) {
            patrolPath.advance();
        }
        stepTowards(patrolPath.current(), ctx);
    }

    /** Satu langkah menuju target dengan BFS (menghindari block, bomb, enemy lain). */
    protected boolean stepTowards(Position target, EnemyContext ctx) {
        Optional<Direction> step = Pathfinder.nextStep(position, target, ctx,
                p -> ctx.isWalkable(p) && !ctx.isOccupiedByEnemy(p, this));
        return step.isPresent() && tryMove(step.get(), ctx);
    }

    public PatrolPath getPatrolPath() {
        return patrolPath;
    }

    @Override
    protected void onReset() {
        patrolPath.reset();
    }
}
