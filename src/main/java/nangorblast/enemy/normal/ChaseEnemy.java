package nangorblast.enemy.normal;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;

import nangorblast.common.Position;
import nangorblast.enemy.EnemyContext;

/**
 * Chase Enemy (F05.2 poin 2-5).
 * PATROL ketika player di luar jarak deteksi, CHASE ketika player berada
 * dalam jarak deteksi (default 3 tile, jarak Manhattan). Saat kembali ke
 * PATROL, enemy berjalan kembali ke waypoint patrol terdekat.
 */
public class ChaseEnemy extends NormalEnemy {

    public enum Mode { PATROL, CHASE }

    public static final int DEFAULT_DETECTION_RANGE = 3;

    private static final Logger LOG = System.getLogger(ChaseEnemy.class.getName());

    private final int detectionRange;
    private volatile Mode mode = Mode.PATROL;

    public ChaseEnemy(Position spawn, PatrolPath path) {
        this(spawn, path, DEFAULT_SPEED, DEFAULT_DETECTION_RANGE);
    }

    public ChaseEnemy(Position spawn, PatrolPath path, double speed, int detectionRange) {
        super(spawn, path, speed);
        this.detectionRange = detectionRange;
    }

    @Override
    protected void tick(double dt, EnemyContext ctx) {
        updateMode(ctx);
        int steps = consumeSteps(dt);
        for (int i = 0; i < steps; i++) {
            if (mode == Mode.CHASE) {
                stepTowards(ctx.nearestPlayer(position), ctx);
            } else {
                patrolStep(ctx);
            }
            updateMode(ctx);
        }
    }

    private void updateMode(EnemyContext ctx) {
        boolean inRange = position.manhattan(ctx.nearestPlayer(position)) <= detectionRange;
        Mode next = inRange ? Mode.CHASE : Mode.PATROL;
        if (next != mode) {
            LOG.log(Level.DEBUG, "{0} {1} -> {2}", getId(), mode, next);
            if (next == Mode.PATROL) {
                patrolPath.retargetNearest(position);
            }
            mode = next;
        }
    }

    public Mode getMode() {
        return mode;
    }

    public int getDetectionRange() {
        return detectionRange;
    }

    @Override
    protected void onReset() {
        super.onReset();
        mode = Mode.PATROL;
    }
}
