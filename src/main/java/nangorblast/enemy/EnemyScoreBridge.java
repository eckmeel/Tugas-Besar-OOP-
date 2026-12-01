package nangorblast.enemy;

import nangorblast.core.GameEventListener;

/**
 * Meneruskan event "enemy dikalahkan" dari modul Enemy ke
 * {@link GameEventListener} milik Core, misalnya {@code ScoreManager} (F08).
 *
 * Adapter pattern: {@link EnemyEventListener} mengirim objek Enemy dan
 * skornya, sedangkan {@link GameEventListener} cukup menerima skor.
 *
 * Contoh di kelas GameWorld hasil integrasi:
 * <pre>
 *   public void addEventListener(GameEventListener listener) {
 *       enemyController.addListener(new EnemyScoreBridge(listener));
 *   }
 * </pre>
 */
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
