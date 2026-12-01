package nangorblast.core;

/**
 * Observer untuk kejadian penting di dalam permainan.
 *
 * Modul lain (misalnya Enemy) cukup memanggil listener ini ketika musuh
 * dikalahkan, tanpa perlu tahu siapa yang menghitung skor. Bisa dipanggil
 * dari thread mana saja, jadi implementasinya harus thread-safe.
 */
public interface GameEventListener {

    /** Dipanggil ketika Normal Enemy atau Boss Enemy dikalahkan. */
    void onEnemyDefeated(int scoreValue);
}
