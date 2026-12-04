package nangorblast.enemy;

import nangorblast.core.TickLoop;

public class EnemyLoop extends TickLoop {

    public static final String THREAD_NAME = "enemy-loop";

    private final EnemyController controller;

    public EnemyLoop(EnemyController controller) {
        super(THREAD_NAME, EnemyController.TICK_MILLIS);
        this.controller = controller;
    }

    @Override
    protected void onTick(double dt) {
        controller.tick(dt);
    }
}
