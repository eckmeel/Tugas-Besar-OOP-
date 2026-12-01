package nangorblast.enemy;

/**
 * Observer untuk event enemy. Contoh: modul Score (F08) mendengarkan
 * {@link #onEnemyDefeated} untuk menambah skor.
 *
 * Bisa dipanggil dari thread enemy-loop maupun thread explosion, jadi
 * implementasinya harus thread-safe (misal pakai AtomicInteger).
 */
public interface EnemyEventListener {

    void onEnemyDefeated(Enemy enemy, int scoreValue);

    default void onEnemySpawned(Enemy enemy) { }
}
