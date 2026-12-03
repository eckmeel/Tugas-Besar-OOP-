package nangorblast.enemy;

import nangorblast.core.GameEventListener;

public class EnemyScoreBridge implements EnemyEventListener {

    private final GameEventListener target;

    public EnemyScoreBridge(GameEventListener target) {
        this.target = target;
    }

    @Override
    public void onEnemyDefeated(Enemy enemy, int scoreValue) {
        target.onEnemyDefeated(scoreValue);
    }
}
