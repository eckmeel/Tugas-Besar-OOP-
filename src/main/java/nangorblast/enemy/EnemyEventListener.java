package nangorblast.enemy;

public interface EnemyEventListener {

    void onEnemyDefeated(Enemy enemy, int scoreValue);

    default void onEnemySpawned(Enemy enemy) { }
}
