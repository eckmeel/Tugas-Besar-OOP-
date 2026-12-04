package nangorblast.enemy.normal;

import nangorblast.common.Position;
import nangorblast.enemy.EnemyContext;

public class PatrolEnemy extends NormalEnemy {

    public PatrolEnemy(Position spawn, PatrolPath path) {
        this(spawn, path, DEFAULT_SPEED);
    }

    public PatrolEnemy(Position spawn, PatrolPath path, double speed) {
        super(spawn, path, speed);
    }

    @Override
    protected void tick(double dt, EnemyContext ctx) {
        int steps = consumeSteps(dt);
        for (int i = 0; i < steps; i++) {
            patrolStep(ctx);
        }
    }
}
